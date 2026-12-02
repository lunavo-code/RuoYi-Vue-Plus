package org.dromara.common.miniapp.weixin.controller;

import cn.binarywang.wx.miniapp.api.WxMaService;
import cn.binarywang.wx.miniapp.bean.WxMaMessage;
import cn.binarywang.wx.miniapp.constant.WxMaConstants;
import cn.binarywang.wx.miniapp.util.WxMaConfigHolder;
import cn.dev33.satoken.annotation.SaIgnore;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.dromara.common.core.utils.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;

@RestController
@RequestMapping("/wx/portal/{appid}")
@SaIgnore
@Slf4j
@RequiredArgsConstructor
public class WeixinPortalMsgController {
    private final WxMaMultiServices multiServices;

    @GetMapping(produces = "text/plain;charset=utf-8")
    public String authGet(@PathVariable String appid,
                          @RequestParam(name = "signature", required = false) String signature,
                          @RequestParam(name = "timestamp", required = false) String timestamp,
                          @RequestParam(name = "nonce", required = false) String nonce,
                          @RequestParam(name = "echostr", required = false) String echostr
    ) {
        log.info("接收到来自微信服务器的认证消息：signature = [{}], timestamp = [{}], nonce = [{}], echostr = [{}]", signature, timestamp, nonce, echostr);
        if (StringUtils.isAnyBlank(signature, timestamp, nonce, echostr)) {
            throw new IllegalArgumentException("请求参数非法，请核实!");
        }
        WxMaService wxMaService = getService(appid);
        boolean checked = wxMaService.checkSignature(timestamp, nonce, signature);
        WxMaConfigHolder.remove(); // 清理ThreadLocal
        return checked ? echostr : "error";
    }

    @PostMapping
    public String authPost(@PathVariable String appid,
                           @RequestBody String requestBody,
                           @RequestParam(name = "msg_signature", required = false) String msgSignature,
                           @RequestParam(name = "encrypt_type", required = false) String encryptType,
                           @RequestParam(name = "signature", required = false) String signature,
                           @RequestParam("timestamp") String timestamp,
                           @RequestParam("nonce") String nonce
    ) {
        log.info("接收微信请求：[msg_signature=[{}], encrypt_type=[{}], signature=[{}], timestamp=[{}], nonce=[{}], requestBody=[{}]", msgSignature, encryptType, signature, timestamp, nonce, requestBody);

        WxMaService wxMaService = getService(appid);
        final boolean isJson = Objects.equals(wxMaService.getWxMaConfig().getMsgDataFormat(), WxMaConstants.MsgDataFormat.JSON);

        WxMaMessage inMessage = null;
        if (StringUtils.isBlank(encryptType)) {
            inMessage = isJson ? WxMaMessage.fromJson(requestBody) : WxMaMessage.fromXml(requestBody);
        } else if ("aes".equals(encryptType)) {
            inMessage = isJson ? WxMaMessage.fromEncryptedJson(requestBody, wxMaService.getWxMaConfig()) : WxMaMessage.fromEncryptedXml(requestBody, wxMaService.getWxMaConfig(), timestamp, nonce, msgSignature);
        }

        WxMaConfigHolder.remove(); // 清理ThreadLocal

        if (inMessage == null) throw new RuntimeException("不可识别的加密类型：" + encryptType);

        log.error(inMessage.toString());
        return "success";
    }

    private WxMaService getService(String appid) {
        WxMaService wxMaService = multiServices.getWxMaService(appid);
        if (wxMaService == null) throw new IllegalArgumentException(String.format("未找到对应appid=[%s]的配置，请核实！", appid));
        return wxMaService;
    }

}
