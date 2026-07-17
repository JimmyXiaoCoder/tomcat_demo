package com.example.demo.api;

import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;

@Path("/assets")
@Produces(MediaType.APPLICATION_JSON)
public interface AssetRestClient {

    @GET
    List<AssetDto> listAssets();
}
