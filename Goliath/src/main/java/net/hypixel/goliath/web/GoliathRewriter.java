package net.hypixel.goliath.web;

import org.apache.catalina.valves.rewrite.RewriteMap;

public class GoliathRewriter implements RewriteMap {
    @Override
    public String setParameters(String s) {
        return null;
    }

    @Override
    public String lookup(String s) {
        if (s.startsWith("/login")) {
            return s;
        }
        return "/index.jsp";
    }
}
