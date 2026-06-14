# 开发 CLI 工具解析数据

> **Workspace:** /home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-8

---

**User**

开发一个命令行工具（CLI），接受  --mode mpm/cpm  和  --data <string>  参数，调用  DecoderMpm.decode()  或  DecoderCpm.decode()  解析输入，将解析结果以 JSON 格式输出到控制台，对异常情况打印友好错误信息并以非零状态码退出。

**Assistant**

我还需要检查一下测试文件和可用的 JSON 库：

现在，我来创建 CLI 主类：

现在让我来配置 Maven jar 插件，设置主类入口点，并添加带有 classpath 的 maven-shade-plugin，以创建一个可运行的 fat jar。

构建成功。现在我来测试一下这个 CLI：

MPM 模式正常工作。现在测试 CPM 模式：

CPM 模式可以运行，但输出包含原始字节数组。让我检查 CPM 模型类以改进序列化：

我现在对模型有了彻底的理解。让我更新 CLI，使用自定义的 Gson 序列化器，以使 CPM 输出更具可读性：

现在重新构建并测试：

现在让我来测试所有的场景：

CPM 的 `value` 仍然为 `payloadFormatIndicator` 输出数字数组。这是因为 `registerTypeAdapter` 只注册了精确的类型匹配，而 `PayloadFormatIndicator` 是 `BERTLV` 的子类。我需要改用 `registerTypeHierarchyAdapter`。

CPM 输出现在可读性很好。我来测试一下错误场景：

所有错误场景都得到了妥善处理。我也来验证一下 MPM 输出在修改后仍然正常工作：

现在，我还要运行现有测试，以确保没有引入任何问题：

所有测试通过。我还将添加一个 CLI 测试类：

所有测试都通过了。我还将运行完整的测试套件，以确保没有东西被破坏：

所有测试均已通过。让我检查一下诊断信息：

CLI 工具开发完成。以下是实现总结：

## 修改的文件

### 1. [pom.xml](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-8/pom.xml)
- 添加了 **Gson 2.10.1** 依赖，用于 JSON 序列化
- 配置了 **maven-jar-plugin**，设置 `Main-Class` 为 `com.emv.qrcode.QrCodeDecoderCli`
- 配置了 **maven-shade-plugin**，生成包含所有依赖的可执行 fat jar（classifier: `with-dependencies`）

### 2. [QrCodeDecoderCli.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-8/src/main/java/com/emv/qrcode/QrCodeDecoderCli.java) (新建)
核心 CLI 入口类，包含：

- **参数解析**：`parseArgs()` 方法解析 `--mode mpm/cpm` 和 `--data <string>` 参数，对缺失参数、无效 mode 值、空数据等情况抛出 `CliArgumentException`
- **解码分发**：`decode()` 方法根据 mode 调用 `DecoderMpm.decode()` 或 `DecoderCpm.decode()`
- **JSON 输出**：使用 Gson 的 `setPrettyPrinting()` 格式化输出，并注册了自定义序列化器：
  - `BERTagSerializer`：将 `BERTag` 序列化为十六进制字符串（如 `"85"`, `"4F"`）
  - `BERTLVSerializer`：将 `BERTLV` 及其子类序列化为 `{ "tag": "hex", "value": "stringValue" }` 格式，使用 `registerTypeHierarchyAdapter` 确保子类也能正确序列化
- **错误处理**：
  - 参数错误 → stderr 输出友好信息，exit code **1**
  - 解码异常 → stderr 输出友好信息，exit code **2**

### 3. [QrCodeDecoderCliTest.java](file:///home/jiangyong/ws/bytedance/solo0601/JY-075/JY-075-8/src/test/java/com/emv/qrcode/QrCodeDecoderCliTest.java) (新建)
单元测试，覆盖参数解析和解码分发的各种场景。

## 使用方式

```bash
# 构建
mvn package -DskipTests

# MPM 模式解码
java -jar target/emv-qrcode-0.1.5-SNAPSHOT-with-dependencies.jar \
  --mode mpm \
  --data "000201010211520441115303156540523.725802CN5914BEST TRANSPORT6007BEIJING6304A13A"

# CPM 模式解码（输入为 Base64 编码）
java -jar target/emv-qrcode-0.1.5-SNAPSHOT-with-dependencies.jar \
  --mode cpm \
  --data "hQVDUFYwMWEaTwegAAAAVVVVVw8SNFZ4kBI0WNGRIgESNF8="
```

---

