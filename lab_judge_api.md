# 编译评测服务接口约定

学生提交实验代码后，EduHub 会选取 `lab_judge_service` 中第一条启用记录，对配置的 `endpoint` 发起 HTTP POST。请求超时为 40 秒，Content-Type 为 `application/json`。

请求示例：

```json
{
  "submissionId": 17,
  "language": "PYTHON",
  "sourceCode": "a, b = map(int, input().split())\nprint(a + b)",
  "timeLimitMs": 2000,
  "memoryLimitMb": 256,
  "testcases": [
    {
      "testcase_id": 3,
      "case_name": "基础样例",
      "input_data": "2 3",
      "expected_output": "5",
      "score": 50,
      "is_hidden": false
    }
  ]
}
```

响应必须是 2xx JSON，格式示例：

```json
{
  "status": "ACCEPTED",
  "compileOutput": "",
  "errorMessage": "",
  "results": [
    {
      "testcaseId": 3,
      "caseName": "基础样例",
      "passed": true,
      "actualOutput": "5",
      "runtimeMs": 12,
      "errorMessage": ""
    }
  ]
}
```

`status` 可取 `ACCEPTED`、`WRONG_ANSWER`、`COMPILE_ERROR`、`RUNTIME_ERROR`、`TIME_LIMIT_EXCEEDED`、`MEMORY_LIMIT_EXCEEDED`。每个 `results` 项使用 `testcaseId` 对应数据库用例；EduHub 汇总通过数、分数和耗时，并保存逐用例输出。服务超时、不可达或响应无效时，代码仍保留为待处理提交，错误原因会显示给教师，教师仍可人工审核并反馈。

评测服务必须在隔离环境编译运行不可信代码，并实施 CPU、内存、运行时间和网络访问限制；不要直接在 EduHub 应用进程中执行学生代码。
