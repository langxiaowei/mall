package com.qfedu.order.config;

import com.github.wxpay.sdk.WXPayConfig;

import java.io.InputStream;

/**
 * 微信支付配置类
 *
 * ⚠️ 注意：
 * 这是为了让 WXPay SDK 知道你的商户身份、密钥、证书等信息。
 * 这些参数全部来自微信商户平台。
 */
public class MyPayConfig implements WXPayConfig {

    /**
     * 1）公众号 / 小程序 / App 的 AppID
     * —— 用来标识你是哪一个微信应用
     *
     * 登录微信商户平台 → 产品中心 → 开发配置 可查看
     */
    @Override
    public String getAppID() {
        return "wx632c8f211f8122c6";   // 这里换成你自己的
    }

    /**
     * 2）微信支付商户号（MchID）
     * —— 商户在微信支付的唯一标识，类似账号 ID
     *
     * 微信商户平台首页即可看到（以 14 或 15 开头的数字）
     */
    @Override
    public String getMchID() {
        return "1497984412";   // 商户号
    }

    /**
     * 3）API 密钥（Key）
     * —— 商户后台自行设置的 32 位字符串
     * —— 用于生成签名、验证签名，必须严格保密！
     *
     * 商户平台 → 账户中心 → API安全 → 设置 API 密钥
     */
    @Override
    public String getKey() {
        return "sbNCm1JnevqI36LrEaxFwcaT0hkGxFnC";   // API key
    }

    /**
     * 4）证书（退款 / 企业付款 必须使用）
     *
     * 如果仅做：
     *   - 订单查询
     *   - 关闭订单
     *   - 统一下单
     *   - 付款结果通知
     * **不需要证书**，返回 null 即可。
     *
     * 如果需要退款，必须加载 cert.p12 证书。
     */
    @Override
    public InputStream getCertStream() {
        return null; // 当前项目没有用到退款，所以返回 null 即可
    }


    /**
     * 5）HTTP 连接超时时间（毫秒）
     */
    @Override
    public int getHttpConnectTimeoutMs() {
        return 8000; // 建议 8 秒
    }

    /**
     * 6）HTTP 读超时时间（毫秒）
     */
    @Override
    public int getHttpReadTimeoutMs() {
        return 10000;  // 建议 10 秒
    }
}