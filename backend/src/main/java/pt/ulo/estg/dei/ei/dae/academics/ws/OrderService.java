package pt.ulo.estg.dei.ei.dae.academics.ws;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ejb.EJB;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.OrderBean;
import pt.ulo.estg.dei.ei.dae.academics.ejbs.PackageBean;
import pt.ulo.estg.dei.ei.dae.academics.exceptions.*;
import java.util.List;

@Path("orders")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({"LOGISTICS", "MANAGER", "CUSTOMER"})
public class OrderService {
    @EJB
    private OrderBean orderBean;
    @EJB
    private PackageBean packageBean;
    @Context
    private SecurityContext securityContext;
    @Context
    private UriInfo uriInfo;

    @GET
    @Path("/")
    public List<OrderDTO> getAllOrders(@QueryParam("status") String status) {
        return OrderDTO.from(orderBean.findAll(securityContext.getUserPrincipal().getName(), QueryParameters.status(status)));
    }

    @POST
    @Path("/")
    @RolesAllowed("LOGISTICS")
    public Response createOrder(OrderCreateDTO dto) throws Exception {
        var order = orderBean.create(dto);
        var location = uriInfo.getBaseUriBuilder().path("orders").path(String.valueOf(order.getId())).build();
        return Response.created(location).entity(OrderDTO.from(order)).build();
    }

    @GET
    @Path("{orderId}")
    public OrderDTO getOrder(@PathParam("orderId") String id) throws MyEntityNotFoundException {
        return OrderDTO.from(orderBean.find(QueryParameters.id(id, "orderId"), securityContext.getUserPrincipal().getName()));
    }

    @GET
    @Path("{orderId}/packages")
    public List<PackageSummaryDTO> getPackages(@PathParam("orderId") String id) throws MyEntityNotFoundException {
        return PackageSummaryDTO.from(packageBean.findAll(QueryParameters.id(id, "orderId"), securityContext.getUserPrincipal().getName()));
    }

    @POST
    @Path("{orderId}/packages")
    @RolesAllowed("LOGISTICS")
    public Response createPackage(@PathParam("orderId") String id, PackageCreateDTO dto) throws Exception {
        if (dto == null) throw new IllegalArgumentException("The request body is required");
        long orderId = QueryParameters.id(id, "orderId");
        var shippingPackage = packageBean.create(orderId, dto);
        var location = uriInfo.getBaseUriBuilder().path("orders").path(id).path("packages")
                .path(String.valueOf(shippingPackage.getNumber())).build();
        return Response.created(location).entity(PackageDTO.from(shippingPackage)).build();
    }

    @GET
    @Path("{orderId}/packages/{packageNumber}")
    public PackageDTO getPackage(@PathParam("orderId") String id, @PathParam("packageNumber") String number)
            throws MyEntityNotFoundException {
        return PackageDTO.from(packageBean.findWithDetails(QueryParameters.id(id, "orderId"),
                QueryParameters.id(number, "packageNumber"), securityContext.getUserPrincipal().getName()));
    }

    @PUT
    @Path("{orderId}/status")
    @RolesAllowed("LOGISTICS")
    public OrderDTO deliverOrder(@PathParam("orderId") String id, DeliveryUpdateDTO dto) throws MyEntityNotFoundException {
        if (dto == null) throw new IllegalArgumentException("The request body is required");
        QueryParameters.delivered(dto.getStatus());
        return OrderDTO.from(orderBean.deliver(QueryParameters.id(id, "orderId")));
    }

    @PUT
    @Path("{orderId}/packages/{packageNumber}/status")
    @RolesAllowed("LOGISTICS")
    public PackageDTO deliverPackage(@PathParam("orderId") String id,
                                     @PathParam("packageNumber") String number, DeliveryUpdateDTO dto)
            throws MyEntityNotFoundException {
        if (dto == null) throw new IllegalArgumentException("The request body is required");
        QueryParameters.delivered(dto.getStatus());
        return PackageDTO.from(packageBean.deliver(QueryParameters.id(id, "orderId"), QueryParameters.id(number, "packageNumber")));
    }
}
