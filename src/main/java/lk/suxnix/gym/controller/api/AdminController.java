package lk.suxnix.gym.controller.api;

import jakarta.servlet.ServletContext;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.entity.Product;
import lk.suxnix.gym.service.*;
import lk.suxnix.gym.util.AppUtil;
import org.glassfish.jersey.media.multipart.ContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataBodyPart;
import org.glassfish.jersey.media.multipart.FormDataParam;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Path("/admin")
public class AdminController {
    @Path("/login")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response adminLogin(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new AdminService().adminLogin(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/add_brand")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addBrand(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new BrandService().addBrand(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/add_category")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addCategory(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new CategoryService().addCategory(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/add_storage")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response addStorage(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new StorageService().addStorage(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/update_stock")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response updateStock(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new StockService().updateStock(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/create_product")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createProduct(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new ProductService().createProduct(adminDTO);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/{productId}/upload_images")
    @PUT
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    public Response uploadProductImages(
            @PathParam("productId") int productId,
            @FormDataParam("images[]") FormDataBodyPart formDataBodyPart,
            @Context ServletContext context) {
        List<FileUploadService.FileItem> fileItems = new ArrayList<>();
        FileUploadService fileUploadService = new FileUploadService(context);
        ProductService productService = new ProductService();
        Product product = productService.getProductById(productId);

        formDataBodyPart.getParent().getBodyParts().forEach(bodyPart -> {
            InputStream inputStream = bodyPart.getEntityAs(InputStream.class);
            ContentDisposition contentDisposition = bodyPart.getContentDisposition();
            System.out.println(contentDisposition.getFileName());
            FileUploadService.FileItem fileItem = fileUploadService.uploadFile("product/" + productId, inputStream, contentDisposition);
            fileItems.add(fileItem);
            product.getImages().add(fileItem.getFullUrl());
        });
        String responseJson = productService.updateProduct(product);
        return Response.ok().entity(responseJson).build();
    }
}
