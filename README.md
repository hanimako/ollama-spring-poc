
# ollama-spring-poc

## 概要

ローカルLLMをJavaのWebアプリケーションから利用するための技術検証プロジェクト。

Microsoft 365のヘルプデスクを題材として、問い合わせのカテゴリー・優先度・対応範囲・エスカレーション要否をAIで判定し、判定結果に応じて回答を生成するWebアプリケーションを構築した。

LLMへの指示文による判定基準の指定、JSON Schemaによる構造化出力、判定結果に基づく処理の制御、データベースへの保存などを実装し、業務システムにAIを組み込む方法を検証する。

## 主な機能

- Web画面からの問い合わせ入力
- AIによる問い合わせのカテゴリー・優先度の判定
- Microsoft 365に関する問い合わせであるかの判定
- エスカレーション要否の判定
- 判定結果に応じたAIによる回答生成
- 問い合わせ内容・判定結果・回答・受付日時の保存
- 問い合わせ履歴の一覧表示

## 使用技術

| 技術 | 用途 |
|---|---|
| Java 21 | プログラミング言語 |
| Spring Boot 4.1.1 | アプリケーション開発フレームワーク |
| Spring MVC | Webアプリケーションの構築 |
| Thymeleaf | Web画面の生成 |
| Spring Data JPA | データベースアクセス |
| Hibernate | O/Rマッピング |
| Jackson | JSONデータの処理 |
| MySQL 8.4 | 問い合わせデータの管理 |
| Docker Compose | MySQLのコンテナ実行環境の管理 |
| Ollama | ローカルAIモデル実行環境 |
| Qwen3（4B） | 問い合わせの判定・回答生成 |
| JSON Schema | AIによる構造化出力の形式定義 |
| Maven | ビルド・依存ライブラリ管理 |

## ディレクトリ構成

```text
ollama-spring-poc/
├── src/
│   ├── main/
│   │   ├── java/
│   │   └── resources/
│   │       ├── application.properties
│   │       ├── static/
│   │       └── templates/
│   └── test/
├── docs/
│   ├── specification.md
│   └── architecture.md
├── .mvn/
├── .gitattributes
├── .gitignore
├── compose.yaml
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

| ディレクトリ | 内容 |
|---|---|
| src/main/java | Javaソースコード |
| src/main/resources | 設定ファイル・HTML・CSS |
| src/test | テストコード |
| docs | 仕様書・設計書 |
| .mvn | Maven Wrapper関連ファイル |

## 環境構築

### 1. 前提条件

- JDK 21
- Docker Desktop
- Ollama

動作確認環境はmacOSとする。

Maven Wrapperを使用するため、Mavenを個別にインストールする必要はない。

### 2. Javaのバージョン確認

```bash
java -version
```

### 3. Ollamaモデルの取得

Ollamaを起動した状態で以下を実行する。

```bash
ollama pull qwen3:4b
```

Qwen3を問い合わせの判定および回答生成に使用する。

### 4. データベース設定

Docker Composeを使用してMySQL 8.4を実行する。

| 項目 | 設定値 |
|---|---|
| コンテナ名 | ollama-poc-mysql |
| データベース名 | ollama_poc |
| ポート番号 | 3306 |
| Dockerボリューム | mysql-data |

MySQLの設定はcompose.yaml、
アプリケーションからの接続設定はapplication.propertiesに記載する。

テーブルの作成・更新はHibernateによって行う。

問い合わせデータはDockerボリュームに永続化する。

## 実行方法

プロジェクトのルートディレクトリから実行する。

### 1. MySQLの起動

Docker Desktopを起動し、以下を実行する。

```bash
docker compose up -d
```

### 2. Ollamaの起動

別のターミナルで以下を実行する。

```bash
ollama serve
```

既にOllamaが起動している場合は不要。

### 3. Spring Bootの起動

プロジェクトのルートディレクトリで以下を実行する。

```bash
./mvnw spring-boot:run
```

### 4. Web画面へのアクセス

ブラウザから以下のURLにアクセスする。

| 画面 | URL |
|---|---|
| 問い合わせ画面 | http://localhost:8080 |
| 問い合わせ履歴画面 | http://localhost:8080/history |

問い合わせ画面では、問い合わせ内容を入力し、
AIによる判定結果と回答を確認できる。

問い合わせ履歴画面では、MySQLに保存された
問い合わせ内容・判定結果・回答・受付日時を確認できる。

## 終了方法

### 1. Spring Bootの停止

実行中のターミナルでCtrl+Cを押す。

### 2. Ollamaの停止

ターミナルから起動した場合はCtrl+Cを押す。

### 3. MySQLの停止

```bash
docker compose down
```

Dockerボリュームに保存された問い合わせデータは保持される。

## 注意事項

- 本プロジェクトは学習・技術検証を目的とする。
- AIモデルの実行およびデータの保存はローカル環境で行う。
- AIによる回答はモデルの学習済み知識に基づく。RAGやWeb検索は使用していない。
- エスカレーションは要否の判定のみとし、担当者への通知機能は実装していない。
- AIによる判定・回答の正確性は保証しない。
- データベースの認証情報はローカル環境での技術検証用とする。

## 関連ドキュメント

- [仕様書](docs/specification.md)
- [設計書](docs/architecture.md)
