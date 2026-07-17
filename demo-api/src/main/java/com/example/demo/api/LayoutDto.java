package com.example.demo.api;

import java.io.Serializable;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "layout")
@XmlAccessorType(XmlAccessType.FIELD)
public class LayoutDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private String assetId;
    private String layoutName;
    private String source;

    public LayoutDto() {
    }

    public LayoutDto(String assetId, String layoutName, String source) {
        this.assetId = assetId;
        this.layoutName = layoutName;
        this.source = source;
    }

    public String getAssetId() {
        return assetId;
    }

    public void setAssetId(String assetId) {
        this.assetId = assetId;
    }

    public String getLayoutName() {
        return layoutName;
    }

    public void setLayoutName(String layoutName) {
        this.layoutName = layoutName;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
