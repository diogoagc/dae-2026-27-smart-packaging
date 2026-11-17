package pt.ulo.estg.dei.ei.dae.academics.ejbs;

import jakarta.ejb.*;
import jakarta.persistence.*;
import jakarta.ws.rs.*;
import jakarta.json.*;
import java.time.*;
import java.util.*;
import pt.ulo.estg.dei.ei.dae.academics.dtos.*;
import pt.ulo.estg.dei.ei.dae.academics.entities.*;
import static pt.ulo.estg.dei.ei.dae.academics.ejbs.HistoryBean.*;

@Stateless
public class ProductQueryBean extends MonitorSupport {

    public PackageViews.Product product(long id, String user) throws Exception {
        var v = find(Product.class, id);
        var p = v.getShippingPackage();
        access.checkOrder(p.getOrder(), user);
        return new PackageViews.Product(id, v.getName(), v.getQuantity(), ref(p), p.getOrder().getId());
    }
}
