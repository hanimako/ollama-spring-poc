
# Microsoft 365 ヘルプデスク 設計書

## 1. システム構成

```mermaid
flowchart LR
    U[利用者] <--> B[Webブラウザ]

    subgraph Local[ローカル環境]
        S[Java / Spring Boot<br/>Spring MVC / Thymeleaf]
        J[Spring Data JPA / Hibernate]

        subgraph Ollama[Ollama]
            Q[Qwen3 4B]
        end

        subgraph Docker[Docker]
            M[(MySQL)]
        end

        S <-->|REST API / JSON| Ollama
        S <--> J
        J <--> M
    end

    B <--> S
```

AIモデルの実行、Webアプリケーション、
データベースへの保存はすべてローカル環境で行う。

## 2. 使用技術と役割

| 技術 | 役割 |
|---|---|
| Java | アプリケーションの実装 |
| Spring Boot | アプリケーション開発フレームワーク |
| Spring MVC | Webリクエストの受付・制御 |
| Thymeleaf | Web画面の生成 |
| Spring Data JPA | データベースアクセス |
| Hibernate | O/Rマッピング |
| Jackson | JSONデータの生成・解析 |
| JSON Schema | AIの構造化出力の形式定義 |
| Ollama | ローカルAIモデル実行環境 |
| Qwen3（4B） | AIモデル（問い合わせ判定・回答生成用） |
| MySQL | 問い合わせデータの管理 |
| Docker Compose | MySQLのコンテナ実行環境の管理 |
| Maven | ビルド・依存ライブラリ管理 |

## 3. 処理フロー

### 3.1 問い合わせ受付から回答生成まで

```mermaid
flowchart TD
    A[問い合わせ入力]
    B[受付日時の取得]
    C[AIによる問い合わせの分類・判定]
    D[JSON形式の判定結果を取得]
    E{対応範囲内か}
    F{エスカレーションが必要か}
    G[AIによる回答生成]
    H[問い合わせデータをDBに保存]
    I[判定結果・回答を画面に表示]

    A --> B --> C --> D --> E
    E -->|対象| F
    E -->|対象外| H
    F -->|不要| G
    F -->|必要| H
    G --> H --> I
```

1. Web画面から問い合わせを受け付ける。
2. 問い合わせの受付日時を取得する。
3. 問い合わせ内容と判定基準をAIに渡す。
4. JSON形式で判定結果を取得する。
5. Java側で判定結果を確認し、回答生成の要否を決定する。
6. 回答生成が必要な場合は、再度AIを呼び出す。
7. 問い合わせ内容・判定結果・回答・受付日時をMySQLに保存する。
8. 判定結果と回答をWeb画面に表示する。

### 3.2 問い合わせ履歴の表示

```mermaid
flowchart TD
    A[問い合わせ履歴画面へのアクセス]
    B[MySQLから問い合わせデータを取得]
    C[問い合わせ日時の降順で取得]
    D[問い合わせ履歴を一覧表示]

    A --> B --> C --> D
```

問い合わせ日時が同じ場合はIDの降順とする。

日時が登録されていない既存データは一覧の末尾に表示する。

## 4. AIとの連携

### 4.1 Ollama API

| 項目 | 設定値 |
|---|---|
| AIモデル実行環境 | Ollama |
| AIモデル | qwen3:4b |
| API | /api/chat |
| 通信方式 | HTTP |
| データ形式 | JSON |
| 接続先 | localhost:11434 |

JavaからOllama APIを呼び出し、
ローカル環境で動作するQwen3を利用する。

### 4.2 問い合わせの分類・判定

LLMへの指示文に判定基準を記述し、
問い合わせ内容とともにAIに渡す。

JSON Schemaを使用して、AIの出力形式を指定する。

| 項目 | 型 | 値 |
|---|---|---|
| category | String | 質問／障害／要望 |
| priority | String | 低／中／高 |
| inScope | boolean | true／false |
| needsEscalation | boolean | true／false |

AIの出力例：

```json
{
  "category": "質問",
  "priority": "低",
  "inScope": true,
  "needsEscalation": false
}
```

取得したJSONデータをJacksonで解析し、
Javaのオブジェクトに変換する。

構造化されたデータとして取得することで、
AIの判定結果を業務ロジックで利用できる。

### 4.3 判定結果に基づく処理制御

AIによる回答生成の要否はJava側で制御する。

```java
if (classification.inScope() && !classification.needsEscalation()) {
    // AIによる回答生成
}
```

AIは問い合わせ内容の判定を担当し、
Javaは判定結果に基づく処理の制御を担当する。

AIにすべての処理を任せるのではなく、
AIと従来のプログラムで役割を分担する。

### 4.4 回答生成

回答生成が必要な場合は、
問い合わせ内容を再度Ollama APIに渡す。

Qwen3の学習済み知識に基づいて回答を生成する。

RAGによる文書検索やWeb検索は行わない。

## 5. クラス構成

```mermaid
flowchart TD
    A[HomeController]
    B[InquiryService]
    C[OllamaService]
    D[InquiryRepository]
    E[(MySQL)]
    F[Ollama / Qwen3]

    A --> B
    B --> C
    B --> D
    C <--> F
    D <--> E
```

| クラス | 役割 |
|---|---|
| OllamaSpringPocApplication | Spring Bootの起動 |
| HomeController | Webリクエストの受付・画面遷移 |
| InquiryService | 問い合わせ処理・回答生成の制御・データ保存 |
| OllamaService | Ollama APIの呼び出し・JSONデータの処理 |
| ClassificationResult | AIによる分類・判定結果の保持 |
| InquiryResult | 判定結果・回答の保持 |
| InquiryRepository | 問い合わせデータの保存・取得 |
| Inquiry | 問い合わせデータのエンティティ |

## 6. データ管理

### 6.1 保存する情報

| 項目 | 内容 |
|---|---|
| ID | 問い合わせデータの識別子 |
| 問い合わせ日時 | 問い合わせの受付日時 |
| 問い合わせ内容 | 利用者が入力した文章 |
| カテゴリー | 質問／障害／要望 |
| 優先度 | 低／中／高 |
| 対応範囲 | 対象／対象外 |
| エスカレーション | 必要／不要 |
| 回答 | AIが生成した回答 |

### 6.2 データベース構成

| 項目 | 設定値 |
|---|---|
| DBMS | MySQL 8.4 |
| データベース名 | ollama_poc |
| 実行環境 | Docker |
| データの永続化 | Dockerボリューム（mysql-data） |
| テーブル管理 | Hibernate（ddl-auto=update） |

Spring Data JPAおよびHibernateを使用して、
問い合わせデータの保存・取得を行う。

## 7. 画面構成

| URL | HTTPメソッド | 処理 |
|---|---|---|
| / | GET | 問い合わせ画面の表示 |
| /classify | POST | 問い合わせの判定・回答生成 |
| /history | GET | 問い合わせ履歴の表示 |

| ファイル | 役割 |
|---|---|
| index.html | 問い合わせ画面 |
| history.html | 問い合わせ履歴画面 |
| style.css | 共通の画面デザイン |

## 8. 技術検証・実装時期

- 2026年8月〜9月：技術検証・実装
- 2026年12月1日：再動作確認・画面構成の整理・問い合わせ日時の追加
```
