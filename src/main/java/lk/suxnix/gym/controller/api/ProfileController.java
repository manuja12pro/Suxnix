package lk.suxnix.gym.controller.api;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.suxnix.gym.annotation.IsUser;
import lk.suxnix.gym.dto.UserDTO;
import lk.suxnix.gym.service.ProfileService;
import lk.suxnix.gym.util.AppUtil;

@Path("/profiles")
public class ProfileController {
    @IsUser
    @Path("/user_profile")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadUserProfile(@Context HttpServletRequest request) {
        String responseJson = new ProfileService().userProfile(request);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/update-profile")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateUserProfile(String data){
        UserDTO userDTO = AppUtil.GSON.fromJson(data, UserDTO.class);
        String responseJson = new ProfileService().updateUserProfile(userDTO);
        return Response.ok().entity(responseJson).build();
    }
}
