package org.dromara.common.miniapp.weixin.util;

import cn.binarywang.wx.miniapp.api.WxMaService;
import com.binarywang.spring.starter.wxjava.miniapp.service.WxMaMultiServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WxJavaUtils {

    private static WxMaMultiServices multiServices;

    @Autowired
    public void setMultiServices(WxMaMultiServices multiServices) {
        WxJavaUtils.multiServices = multiServices;
    }

    public static WxMaService getWxMaService(String appid) {
        if (appid == null) throw new IllegalArgumentException("appid值为null，请核实！");
        WxMaService wxMaService = multiServices.getWxMaService(appid);
        if (wxMaService == null) throw new IllegalArgumentException(String.format("未找到对应appid=[%s]的配置，请核实！", appid));
        return wxMaService;
    }

}
