package onl.amtrs.authsample.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Securityの全体設定クラス。
 * SAML2によるSSO（Keycloak連携）を用いた認証・認可を構成する。
 * 認可ルール、ログイン・ログアウトの遷移先、SAMLメタデータ生成などを定義。
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {
	
	/**
	 * REST API除外用フィルターチェーン
	 * @param httpSecurity	Spring SecurityのHttpSecurity設定オブジェクト
	 * @return				セキュリティフィルタチェーン
	 * @throws Exception	セキュリティ設定中の例外
	 */
	@Bean
	public SecurityFilterChain filterApiChain(HttpSecurity httpSecurity)
			throws Exception {
		httpSecurity
				// この設定は /contextPath/rest/** にマッチするURLだけに適用される
				.securityMatcher("/contextPath/rest/**")
				// REST APIでは通常ブラウザのCSRFトークンを使わないため、CSRF保護を無効化
				.csrf(csrf -> csrf.disable())
				// セッションを使わない（＝毎回ステートレスなリクエストとして扱う）
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(authz -> authz
						// この特定のRESTエンドポイントは認証なしでアクセスを許可
						.requestMatchers("/contextPath/rest/apiEndpoint").permitAll()
						 // それ以外の /contextPath/rest/** 配下のURLは認証が必要
						.anyRequest().authenticated());
		return httpSecurity.build();

	}

	/**
	 * Spring Securityのフィルタチェーン設定を構築する。
	 * 本設定ではSAML2を利用したSSO（Keycloak連携）を行う。
	 * @param httpSecurity	Spring SecurityのHttpSecurity設定オブジェクト
	 * @return				セキュリティフィルタチェーン
	 * @throws Exception	セキュリティ設定中の例外
	 */
	@Bean
	public SecurityFilterChain filterChain(HttpSecurity httpSecurity)
			throws Exception {
		httpSecurity
				// ===== 認可設定 =====
				.authorizeHttpRequests(authz -> authz
						// 誰でもアクセス可能なエンドポイント（用途：トップページやログイン導線用）
						.requestMatchers("/").permitAll()
						// 上記以外のエンドポイントは認証が必要
						.anyRequest().authenticated())
				// ===== 認証（SAML2）設定 =====
				.saml2Login(saml2Login -> saml2Login
						// SAML2ログイン成功後のリダイレクト先
						.defaultSuccessUrl("/auth/home"))
				// ===== Spring Securityログアウト設定 ====
				// ＊この設定ではKeycloak側のログアウトは行わない（Keycloak連動は別途実装）
				.logout(logout -> logout
						// Spring Securityのセッション終了後のリダイレクト先
						.logoutSuccessUrl("/"))
	            // ===== メタデータ生成 =====
	            // このエンドポイントにアクセスすると、SP（サービスプロバイダ）メタデータXMLを生成
	            // http://localhost:xxxx/saml2/service-provider-metadata/my-client
	            // このXMLをKeycloakのSAMLクライアント設定にインポートできる
				// 不要時はコメント化しておくこと
				.saml2Metadata(Customizer.withDefaults())
				// ===== CSRF対策設定 =====
				// POST等の状態変更リクエストにCSRFトークンを要求する。
				// 特定パスだけ無効化する場合は
				// .csrf(csrf -> csrf.ignoringRequestMatchers("/contextPath/endPoint"));とする。
				.csrf(Customizer.withDefaults());
		return httpSecurity.build();
	}

}
