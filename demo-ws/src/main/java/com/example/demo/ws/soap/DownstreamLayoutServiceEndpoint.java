package com.example.demo.ws.soap;

import com.example.demo.api.LayoutServiceClient;

public class DownstreamLayoutServiceEndpoint implements LayoutServiceClient {

    private String layoutPrefix = "LAYOUT-";

    @Override
    public String resolveLayoutName(String assetId) {
        return layoutPrefix + assetId;
    }

    public void setLayoutPrefix(String layoutPrefix) {
        this.layoutPrefix = layoutPrefix;
    }
}
