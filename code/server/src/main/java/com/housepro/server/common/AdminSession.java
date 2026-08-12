package com.housepro.server.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 管理端登录会话：内存 token 对应的身份信息（经纪人/管理员）。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminSession implements Serializable {

    private Long id;
    private String username;
   /** admin / agent */
   private String role;
   /** role=agent 时关联 agent.id，管理员为 null */
   private Long agentId;
    public boolean isAdmin() {
        return "admin".equals(role);
    }

    public boolean isSales() {
        return "sales".equals(role);
    }

    public boolean isManager() {
        return isAdmin() || "store_manager".equals(role);
    }
}
