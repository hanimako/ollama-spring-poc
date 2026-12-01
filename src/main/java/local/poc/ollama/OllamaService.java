package local.poc.ollama;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.springframework.stereotype.Service;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class OllamaService {

  private final HttpClient httpClient = HttpClient.newHttpClient();
  private final ObjectMapper mapper = new ObjectMapper();

  public ClassificationResult classify(String inquiry) throws Exception {

    String content = """
          次の問い合わせを分類してください。
          このシステムはMicrosoft 365に関する問い合わせを対象としています。

          分類基準（category)：
          質問＝使用方法や仕様について尋ねている。
          障害＝正常に利用できない、エラーが発生している。
          要望＝機能追加や改善を希望している。

          優先度基準（priority）：
          高＝直ちに対応が必要、業務停止中、または誤操作により重大な影響が生じる可能性がある。
          中＝業務に支障があるが、代替手段がある、または緊急性が低い。
          低＝業務への影響が小さく、急いで対応する必要がない。

          対象範囲（inScope）：
          Microsoft 365に関係する場合はtrue
          Microsoft 365に関係しない場合はfalse

          要エスカレーション（needsEscalation）：
          社内固有の設定、権限変更、管理者操作が必要な場合はtrue。
          一般的な操作方法だけで回答可能な場合はfalse。

          問い合わせ：
          %s

          /no_think
          """.formatted(inquiry);

    String formatJson = """
    {
      "type": "object",
      "properties": {
        "category": {
          "type": "string",
          "enum": ["質問", "障害", "要望"]
        },
        "priority": {
          "type": "string",
          "enum": ["低", "中", "高"]
        },
        "inScope": {
          "type": "boolean"
        },
        "needsEscalation": {
          "type": "boolean"
        }
      },
      "required": ["category", "priority", "inScope", "needsEscalation"]
    }
    """;

    JsonNode result = mapper.readTree(callOllama(content, formatJson));

    String category = result.path("category").stringValue();
    String priority = result.path("priority").stringValue();
    boolean inScope = result.path("inScope").booleanValue();
    boolean needsEscalation = result.path("needsEscalation").booleanValue();

    return new ClassificationResult(category, priority, inScope, needsEscalation);
  }

  public String generateAnswer(String inquiry) throws Exception {

    String content = """
        次のMicrosoft 365に関する問い合わせに直接回答してください。

        回答のルール：
        - 自然な日本語で簡潔に回答する。
        - 関数や数式を説明する場合は、具体的な使用例を1つ示す。
        - 不要な前置きや補足説明は省略する。
        - Markdownの装飾やコードブロックは使用しない。
        - 回答は原則として2〜3文程度とする。

        回答例（関数や数式に関する質問の場合）：
        COUNTIF関数を使用します。例えば、A1:A100の範囲で「完了」の個数を数えるには、=COUNTIF(A1:A100,"完了") と入力します。

        問い合わせ：
        %s

        /no_think
        """.formatted(inquiry);

    String formatJson = """
      {
        "type": "object",
        "properties": {
          "answer": {
            "type": "string"
          }
        },
        "required": ["answer"]
      }
      """;

    JsonNode result = mapper.readTree(callOllama(content, formatJson));

    return result.path("answer").stringValue();
  }

  private String callOllama(String content, String formatJson) throws Exception {

    String contentJson = mapper.writeValueAsString(content);

    String json = """
        {
          "model": "qwen3:4b",
          "messages": [
            {
              "role": "user",
              "content": %s
            }
          ],
          "stream": false,
          "format": %s
        }
        """.formatted(contentJson, formatJson);

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create("http://localhost:11434/api/chat"))
        .header("Content-Type", "application/json")
        .POST(HttpRequest.BodyPublishers.ofString(json))
        .build();

    HttpResponse<String> response =
        httpClient.send(request, HttpResponse.BodyHandlers.ofString());

    JsonNode root = mapper.readTree(response.body());

    return root
        .path("message")
        .path("content")
        .stringValue();
  }
}
