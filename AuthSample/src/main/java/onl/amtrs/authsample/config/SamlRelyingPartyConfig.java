package onl.amtrs.authsample.config;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.saml2.core.Saml2X509Credential;
import org.springframework.security.saml2.core.Saml2X509Credential.Saml2X509CredentialType;
import org.springframework.security.saml2.provider.service.registration.InMemoryRelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistration;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrationRepository;
import org.springframework.security.saml2.provider.service.registration.RelyingPartyRegistrations;

/**
 * SAML2 Service Provider (SP) の設定クラス。
 *
 * IdP（Keycloakなど）とのSAML連携に必要な、
 * 証明書・秘密鍵・メタデータの登録を行う。
 * ※本来は自動生成されるが、メタデータのlocationを強制的に設定したときに役立つ。
 */
@Configuration
public class SamlRelyingPartyConfig {

    @Bean
    public RelyingPartyRegistrationRepository relyingPartyRegistrationRepository() throws Exception {

        // ==== (1) サービスプロバイダ用 証明書の読み込み ====
    	// 証明書の作成手順
    	// $ openssl req -new -key private.key -out cert.csr
    	// $ openssl x509 -req -days 365 -in cert.csr -signkey private.key -out certificate.crt
        // classpath内の certificate.crt（公開証明書）をロード
        ClassPathResource certResource = new ClassPathResource("certificate.crt");
        // X.509証明書ファクトリを使ってPEM形式の証明書をパース
        X509Certificate cert;
        try (InputStream is = certResource.getInputStream()) {
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            cert = (X509Certificate) cf.generateCertificate(is);
        }

        // ==== (2) サービスプロバイダ用 秘密鍵の読み込み ====
        // 秘密鍵の作成手順
        //  $ openssl genpkey -algorithm RSA -out private.key -pkeyopt rsa_keygen_bits:2048
        // classpath内の private.key（秘密鍵）を文字列として読み込み
        String keyPem = new String(
                new ClassPathResource("private.key").getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );
               
        // PEMファイルのヘッダ・フッタ・改行を除去してBase64デコード可能に整形
        keyPem = keyPem
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replaceAll("\\s+", ""); // 改行・空白を削除

        // Base64デコード → PKCS#8 形式の鍵バイト配列に変換
        byte[] keyBytes = Base64.getDecoder().decode(keyPem);
        // 秘密鍵の仕様を表すオブジェクトを生成
        PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(keyBytes);
        // 鍵生成ファクトリから PrivateKey オブジェクトを作成（RSA前提）
        PrivateKey key = KeyFactory.getInstance("RSA").generatePrivate(keySpec);

        // ==== (3) SAML署名用の資格情報を生成 ====
        // SAMLで署名に使用する証明書＋秘密鍵をまとめたCredentialを作成
        Saml2X509Credential signingCredential =
                new Saml2X509Credential(key, cert, Saml2X509CredentialType.SIGNING);

        // ==== (4) RelyingPartyRegistrationを構築 ====
        // IdP（Keycloakなど）のメタデータURLを指定して基本情報を読み込む
        RelyingPartyRegistration registration = RelyingPartyRegistrations
                // IdPのメタデータURL。ここからIdPの証明書・エンドポイント情報を自動取得
                // http://{KeycloakHostURL+ContextPath}/realms/{Realm}/protocol/saml/descriptor
                .fromMetadataLocation("http://localhost:8080/realms/demo/protocol/saml/descriptor")
                // 登録ID（アプリ内識別子）
                // KeycloakのクライアントIDを指定する
                .registrationId("my-client")
                // このアプリのEntity ID（IdPに登録してあるSPの識別子と一致させる）
                // KeycloakのクライアントIDを指定する
                .entityId("my-client")
                // IdP（Keycloak）からのSAML Responseを受け取るエンドポイント
                //  => ACS (Assertion Consumer Service) URL 
                // http://{SpringHostURL+ContextPath}/login/saml2/sso/{上のregistrationId}
                // ここの入力内容とKeycloakの「有効なリダイレクトURI」を一致させる
                .assertionConsumerServiceLocation("http://localhost:8081/login/saml2/sso/my-client")
                // 署名用証明書を登録
                .signingX509Credentials(c -> c.add(signingCredential))
                // RelyingPartyRegistrationオブジェクトを生成
                .build();

        // ==== (5) メモリ上の登録リポジトリに格納 ====
        // 複数IdPに対応する場合はListを渡して複数登録も可能。
        return new InMemoryRelyingPartyRegistrationRepository(registration);
        
    }
}