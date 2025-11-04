# SamlAuthSampleOnSpringBoot
KeycloakのSAML認証を使ったSpringBoot実装サンプル

## このサンプルについて
KeycloakのSAML認証をSpringBootで行うためのサンプルプログラムです。

## 構成

### AuthSample
Eclipseプロジェクトフォルダです。上記Keycloakと紐づけてあります。

### keycloak-26.3.2.zip（リポジトリ外）
当サンプル用Keycloakです。開発モードに当サンプルの設定をプリセット済みです。
当ファイルは大きいため、以下OneDrive（公開）からダウンロードしてください。
[Microsoft OneDrive](https://1drv.ms/u/c/4406e3b93858064a/EbjrSKF3FelKmtC2H212gfwBKjrqvH01C1EAdlVUuUB5lQ?e=RRMEqU)

## 起動方法

### keycloak-26.3.2.zip
解凍し、/keycloak-26.3.2/binフォルダで以下のコマンドを実行して起動します。起動が完了すると、`localhost:8080`でKeycloakにアクセスできます。

```shell
$ ./kc.sh start-dev
```

> Windowsの場合はkc.bat

プリセットしているID／パスワードは以下のとおりです。

| 種類                   | ID      | パスワード |
| :--------------------- | :------ | :--------- |
| Keycloak管理コンソール | `admin` | `admin`    |
| SSOログインユーザ      | `demo`  | `demo`     |

### AuthSample

#### 事前準備
SamlRelyingPartyConfig.javaのコメントに記載の通り、OpenSSLを使ってprivate.keyとcertificate.crtを作成し、resourcesフォルダ直下に配置してください。

#### 起動方法
AuthSampleフォルダ内で以下のコマンドを実行して起動します。起動が完了すると、`localhost:8081`でKeycloakにアクセスできます。

```shell
$ ./gradlew bootRun
```

> Windowsの場合はgradlew.bat