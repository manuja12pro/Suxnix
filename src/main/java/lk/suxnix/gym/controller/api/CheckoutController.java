package lk.suxnix.gym.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.suxnix.gym.dto.CheckoutRequestDTO;
import lk.suxnix.gym.service.CheckoutService;
import lk.suxnix.gym.util.AppUtil;

@Path("/checkout")
public class CheckoutController {
    @POST
    @Path("/checkout-process")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response processCheckout(String jsonData, @Context HttpServletRequest request) {
        CheckoutRequestDTO checkoutDTO = AppUtil.GSON.fromJson(jsonData, CheckoutRequestDTO.class);
        String responseJson = new CheckoutService().processCheckout(checkoutDTO, request);
        return Response.ok().entity(responseJson).build();
    }

    @GET
    @Path("/load_billing")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadBilling(@Context HttpServletRequest request) {
        String responseJson = new CheckoutService().loadBillingData(request);
        return Response.ok().entity(responseJson).build();
    }
}
