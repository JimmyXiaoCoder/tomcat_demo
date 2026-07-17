package com.example.demo.api;

import java.io.Serializable;
import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "asset")
@XmlAccessorType(XmlAccessType.FIELD)
public class AssetDto implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private String status;
    private String source;

    public AssetDto() {
    }

    public AssetDto(Long id, String name, String status, String source) {
        this.id = id;
        this.name = name;
        this.status = status;
        this.source = source;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }
}
