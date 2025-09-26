package com.myproject.AgritradeHub.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.AgritradeHub.Model.Orders;
import com.myproject.AgritradeHub.Model.Orders.OrderStatus;
import com.myproject.AgritradeHub.Model.Users;

public interface OrderRepositiory extends JpaRepository<Orders, Long> {

	Object countByFarmerAndOrderStatus = null;

	List<Orders> findAllByFarmer(Users farmer);

	List<Orders> findAllByMerchant(Users merchant);

	Object countByFarmer(Users farmer);

	Object countByFarmerAndOrderStatus(Users farmer, OrderStatus delivered);

}
