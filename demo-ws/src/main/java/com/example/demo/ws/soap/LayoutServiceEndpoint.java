package com.example.demo.ws.soap;

import com.example.demo.api.LayoutDto;
import com.example.demo.api.LayoutService;
import com.example.demo.api.LayoutServiceClient;

public class LayoutServiceEndpoint implements LayoutService {

    private LayoutServiceClient layoutServiceClient;

    @Override
    public LayoutDto findLayout(String assetId) {
        String layoutName = layoutServiceClient.resolveLayoutName(assetId);
        return new LayoutDto(assetId, layoutName, "downstream-soap-client");
    }

    public void setLayoutServiceClient(LayoutServiceClient layoutServiceClient) {
        this.layoutServiceClient = layoutServiceClient;
    }
}
