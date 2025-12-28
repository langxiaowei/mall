package com.qfedu.order.service;
import com.qfedu.fmmall.beans.ShoppingCartVO;
import com.qfedu.fmmall.beans.Orders;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

public interface OrderAddService {

    public List<ShoppingCartVO> save(Orders order, String cids);

}

