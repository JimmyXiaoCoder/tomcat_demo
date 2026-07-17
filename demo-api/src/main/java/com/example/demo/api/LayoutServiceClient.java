package com.example.demo.api;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;

@WebService(targetNamespace = "http://demo.example.com/layout", name = "LayoutServiceClient")
public interface LayoutServiceClient {

    @WebMethod(operationName = "resolveLayoutName")
    String resolveLayoutName(@WebParam(name = "assetId") String assetId);
}
