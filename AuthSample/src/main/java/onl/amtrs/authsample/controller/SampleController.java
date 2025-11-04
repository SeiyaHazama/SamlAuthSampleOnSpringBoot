package onl.amtrs.authsample.controller;

import java.io.IOException;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.saml2.provider.service.authentication.Saml2AuthenticatedPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 検証用のサンプルコントローラ
 * SAML2 (Keycloak) を利用したログイン・ログアウトの動作確認を行う
 * Spring Security標準のログアウトは"/logout"で利用可能
 * Keycloakのセッションも同時に終了する"/logout-all"はControllerで提供
 */
@RequiredArgsConstructor
@Controller
public class SampleController {

	/**
	 * ログインページへの遷移
	 * 未ログイン時もアクセス可能
	 * @return	index画面
	 */
	@GetMapping("/")
	public String slash() {
		return "index";
	}

	/**
	 * Keycloakのログインページへリダイレクト
	 * Spring Security SAML2の認証エンドポイント
	 * "/saml2/authenticate/{registrationId}"に転送することで
	 * 直接Keycloakログイン画面へ遷移できる
	 * @param response		HTTPレスポンス
	 * @throws IOException	リダイレクト送信エラー
	 */
	@GetMapping("/login")
	public void login(HttpServletResponse response) throws IOException {
		response.sendRedirect("/saml2/authenticate/my-client");
	}

	/**
	 * 認証完了後のホーム画面
	 * ログインユーザーのIDおよびSAMLアサーション内の属性を表示する
	 * @param principal	認証済みユーザーのSAML2プリンシパル情報
	 * @param model		ビューへのデータ渡し
	 * @return 			home画面
	 */
	@GetMapping("/auth/home")
	public String authHome(@AuthenticationPrincipal Saml2AuthenticatedPrincipal principal, Model model) {
		model.addAttribute("userId", principal.getName());
		model.addAttribute("attributes", principal.getAttributes());
		return "home";
	}
	
    /**
     * Spring SecurityとKeycloakの両方からログアウトする
     * Spring Secyrityセッションを破棄した上で、Keycloakのログアウトエンドポイントにリダイレクトし、
     * Keycloakセッションも終了させる。
     * 
     * @param request HTTPリクエスト
     * @param response HTTPレスポンス
     * @throws IOException リダイレクト送信エラー
     */
	@GetMapping("/logout-all")
	public void logoutAll(HttpServletRequest request, HttpServletResponse response) throws IOException {
		// セッション破棄（Spring Securityのログアウト処理）
		request.getSession().invalidate();
		// KeycloakのログアウトURLへリダイレクト
		String keycloakLogoutUrl = "http://localhost:8080/realms/demo/protocol/openid-connect/logout";
		response.sendRedirect(keycloakLogoutUrl);
	}

}
