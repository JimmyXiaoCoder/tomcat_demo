package com.example.demo.api;

import javax.jws.WebMethod;
import javax.jws.WebParam;
import javax.jws.WebService;

@WebService(targetNamespace = "http://demo.example.com/layout", name = "LayoutService")
public interface LayoutService {

    @WebMethod(operationName = "findLayout")
    LayoutDto findLayout(@WebParam(name = "assetId") String assetId);
}
