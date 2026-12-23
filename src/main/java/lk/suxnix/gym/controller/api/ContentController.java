package lk.suxnix.gym.controller.api;

import com.google.gson.JsonObject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lk.suxnix.gym.dto.AdminDTO;
import lk.suxnix.gym.service.*;
import lk.suxnix.gym.util.AppUtil;

@Path("/data")
public class ContentController {
    @Path("/cities")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getCities() {
        String loadAllCities = new CityService().loadAllCities();
        return Response.ok().entity(loadAllCities).build();
    }

    @Path("/brands")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getBrands() {
        String loadAllBrands = new BrandService().loadAllBrands();
        return Response.ok().entity(loadAllBrands).build();
    }

    @Path("/brands1")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getBrands1() {
        String loadAllBrands = new BrandService().loadAllBrands();
        return Response.ok().entity(loadAllBrands).build();
    }

    @Path("/product_name")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getProductName() {
        String loadAllProductNames = new ProductService().loadAllProductsName();
        return Response.ok().entity(loadAllProductNames).build();
    }

    @Path("/categories")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getCategories() {
        String loadAllCategories = new CategoryService().loadAllCategories();
        return Response.ok().entity(loadAllCategories).build();
    }

    @Path("/storage")
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public Response getStorage() {
        String loadAllStorage = new StorageService().loadAllStorage();
        return Response.ok().entity(loadAllStorage).build();
    }

    @Path("/load_products")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadProducts() {
        String loadProducts = new ProductService().loadProducts();
        return Response.ok().entity(loadProducts).build();
    }

    @Path("/admin_load_products")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadAdminProducts() {
        String loadAdminProducts = new ProductService().loadAdminProducts();
        return Response.ok().entity(loadAdminProducts).build();
    }

    @Path("/basic-search")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadBasicSearchData(@QueryParam("title")String title){
        String responseJson = new ProductService().getBasicSearchData(title);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/advanced_search")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadAdvancedSearch(String requestData) {
        JsonObject requestObject = AppUtil.GSON.fromJson(requestData, JsonObject.class);
        String advancedSearchData = new ProductService().loadAdvancedSearchData(requestObject);
        return Response.ok().entity(advancedSearchData).build();
    }

    @Path("/single_product")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadSingleProduct(@QueryParam("productId") int id) {
        String responseJson = new ProductService().getSingleProduct(id);
        return Response.ok().entity(responseJson).build();
    }

    @Path("/orders")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadOrders() {
        String jsonResponse = new OrderService().loadOrders();
        return Response.ok().entity(jsonResponse).build();
    }

    @Path("/customers")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadCustomers() {
        String jsonResponse = new UserService().loadCustomers();
        return Response.ok().entity(jsonResponse).build();
    }

    @Path("/stocks")
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response loadStocks() {
        String jsonResponse = new StockService().loadStocks();
        return Response.ok().entity(jsonResponse).build();
    }

    @Path("/deleteStock")
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response createAccount(String data) {
        AdminDTO adminDTO = AppUtil.GSON.fromJson(data, AdminDTO.class);
        String responseJson = new StockService().deleteStock(adminDTO);
        return Response.ok().entity(responseJson).build();
    }
}
