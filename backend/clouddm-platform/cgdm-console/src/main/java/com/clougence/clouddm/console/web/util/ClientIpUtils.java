/*
 * Copyright 2026 杭州开云集致科技有限公司
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.clougence.clouddm.console.web.util;

import com.clougence.utils.StringUtils;

import jakarta.servlet.http.HttpServletRequest;

public class ClientIpUtils {

    private ClientIpUtils(){
    }

    /**
     * 容器环境请求会经过 nginx / ingress 等反向代理，getRemoteAddr() 拿到的是代理的内网 IP，
     * 需要优先从转发头里解析真实客户端 IP。
     */
    public static String getClientIp(HttpServletRequest request) {
        // X-Forwarded-For 是代理链，客户端在最左侧，取第一个有效值
        String xff = request.getHeader("X-Forwarded-For");
        if (StringUtils.isNotBlank(xff)) {
            for (String item : xff.split(",")) {
                String ip = item.trim();
                if (StringUtils.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
                    return ip;
                }
            }
        }

        String realIp = request.getHeader("X-Real-IP");
        if (StringUtils.isNotBlank(realIp) && !"unknown".equalsIgnoreCase(realIp)) {
            return realIp;
        }

        return request.getRemoteAddr();
    }
}
