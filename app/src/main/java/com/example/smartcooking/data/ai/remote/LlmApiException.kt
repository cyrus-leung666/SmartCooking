package com.example.smartcooking.data.ai.remote

/** 大模型接口调用失败（网络、鉴权、限流、响应格式异常等），message 可直接展示给用户。 */
class LlmApiException(
    message: String,
    val statusCode: Int? = null
) : Exception(message)
