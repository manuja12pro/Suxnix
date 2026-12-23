package lk.suxnix.gym.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.suxnix.gym.annotation.IsUser;
import lk.suxnix.gym.dto.UserDTO;
import lk.suxnix.gym.service.CartService;
import lk.suxnix.gym.service.UserService;
import lk.suxnix.gym.util.AppUtil;

@Path("/users")
public class UserController {
    @Path("/register")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createAccount(String data) {
        UserDTO userDTO = AppUtil.GSON.fromJson(data, UserDTO.class);
        String responseJson = new UserService().userRegistration(userDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response userLogin(String data, @Context HttpServletRequest request, @Context HttpServletResponse response) {
        UserDTO userDTO = AppUtil.GSON.fromJson(data, UserDTO.class);
        String responseJson = new UserService().userLogin(userDTO, request, response);
        // manage session cart and db cart
        new CartService().mergeUserCarts(request);
        return Response.ok().entity(responseJson).build();
    }

    @IsUser
    @Path("/logout")
    @GET
    public Response logout(@Context HttpServletRequest request) {

        HttpSession httpSession = request.getSession(false);
        if (httpSession != null && httpSession.getAttribute("user") != null) {
            httpSession.invalidate();
            return Response.status(Response.Status.OK).build();
        } else {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
    }

    @Path("/reset")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response resetPassword(String data) {
        UserDTO userDTO = AppUtil.GSON.fromJson(data, UserDTO.class);
        String responseJson = new UserService().resetPassword(userDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/update-password")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updatePassword(String data) {
        UserDTO userDTO = AppUtil.GSON.fromJson(data, UserDTO.class);
        String responseJson = new UserService().updatePassword(userDTO);
        return Response.ok().entity(responseJson).build();
    }
}
