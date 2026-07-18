package com.example.demo.ws.rest;

import java.util.List;
import com.example.demo.api.AssetDto;
import com.example.demo.api.AssetRestClient;
import com.example.demo.ws.service.AssetService;

public class AssetRestResource implements AssetRestClient {

    private AssetService assetService;

    @Override
    public List<AssetDto> listAssets() {
        return assetService.listAssets();
    }

    public void setAssetService(AssetService assetService) {
        this.assetService = assetService;
    }
}
