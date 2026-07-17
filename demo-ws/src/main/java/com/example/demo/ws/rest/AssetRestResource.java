package com.example.demo.ws.rest;

import java.util.Arrays;
import java.util.List;
import com.example.demo.api.AssetDto;
import com.example.demo.api.AssetRestClient;

public class AssetRestResource implements AssetRestClient {

    private String assetPrefix = "AST-";

    @Override
    public List<AssetDto> listAssets() {
        return Arrays.asList(
                new AssetDto(1001L, assetPrefix + "1001", "ACTIVE", "demo-ws"),
                new AssetDto(1002L, assetPrefix + "1002", "INACTIVE", "demo-ws"));
    }

    public void setAssetPrefix(String assetPrefix) {
        this.assetPrefix = assetPrefix;
    }
}
