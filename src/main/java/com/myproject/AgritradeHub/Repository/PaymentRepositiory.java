package com.myproject.AgritradeHub.Repository;



import org.springframework.data.jpa.repository.JpaRepository;

import com.myproject.AgritradeHub.Model.Payment;


public interface PaymentRepositiory extends JpaRepository<Payment, Long> {

   
	

}
