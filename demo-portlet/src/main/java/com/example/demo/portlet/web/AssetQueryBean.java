package com.example.demo.portlet.web;

import java.util.Collections;
import java.util.List;
import com.example.demo.api.AssetDto;
import com.example.demo.api.AssetRestClient;

public class AssetQueryBean {

    private AssetRestClient assetRestClient;
    private List<AssetDto> assets = Collections.emptyList();
    private String message = "点击“查询资产”开始调用 REST 接口";

    public String queryAssets() {
        try {
            assets = assetRestClient.listAssets();
            message = "查询成功，共 " + assets.size() + " 条资产";
        } catch (Exception ex) {
            assets = Collections.emptyList();
            message = "查询失败: " + ex.getMessage();
        }
        return null;
    }

    public AssetRestClient getAssetRestClient() {
        return assetRestClient;
    }

    public void setAssetRestClient(AssetRestClient assetRestClient) {
        this.assetRestClient = assetRestClient;
    }

    public List<AssetDto> getAssets() {
        return assets;
    }

    public void setAssets(List<AssetDto> assets) {
        this.assets = assets;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
