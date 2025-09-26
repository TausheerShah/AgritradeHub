package com.myproject.AgritradeHub.Controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.AgritradeHub.API.PaymentService;
import com.myproject.AgritradeHub.Model.Orders;
import com.myproject.AgritradeHub.Model.Orders.OrderStatus;
import com.myproject.AgritradeHub.Model.Payment;
import com.myproject.AgritradeHub.Model.ProductCategory;
import com.myproject.AgritradeHub.Model.Products;
import com.myproject.AgritradeHub.Model.Products.ProductStatus;
import com.myproject.AgritradeHub.Model.Users;
import com.myproject.AgritradeHub.Repository.OrderRepositiory;
import com.myproject.AgritradeHub.Repository.PaymentRepositiory;
import com.myproject.AgritradeHub.Repository.ProductCategoryRepository;
import com.myproject.AgritradeHub.Repository.ProductsRepositiory;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Merchant")
public class MerchantController {

    @Autowired
    private HttpSession session;
    
    @Autowired
    private ProductCategoryRepository categoryRepo;
    
    @Autowired
    private ProductsRepositiory productsRepo;
    
    @Autowired
    private PaymentRepositiory paymentRepo;
    
    @Autowired
    private OrderRepositiory orderRepo;
    
    @Autowired
    private PaymentService paymentService;

    @GetMapping("/MerchantDashboard")
    public String ShowMerchantDashboard(Model model,@RequestParam(value = "category",required = false) String category){
       	if(session.getAttribute("loggedInMerchant") == null)
       {
           return "redirect:/merchantLogin";
       }
       	if(category != null && !category.isEmpty())
       	{
       		List<Products> productsList = productsRepo.findAllByCategoryAndStatus(category, ProductStatus.AVAILABLE);
       		model.addAttribute("productsList", productsList);
       	}
       	else {
       		List<Products> productsList = productsRepo.findAll();
			model.addAttribute("productsList", productsList);
		}

       List<ProductCategory> categories = categoryRepo.findAll();
       model.addAttribute("categories", categories);
       

        return "Merchant/MerchantDashboard";
    }

	@GetMapping("/EditProfile")
	public String ShowEditProfile(){
		return "Merchant/EditProfile";
	}
	@GetMapping("/ChangePassword")
	public String ShowChangePassword(){
		return "Merchant/ChangePassword";
	}
@GetMapping("/Logout") 
public String logout(HttpSession session, RedirectAttributes attributes) {
    session.removeAttribute("loggedInMerchant");
    attributes.addFlashAttribute("msg", "You have logged out successfully.");
    return "redirect:/merchantLogin";
}


    @GetMapping("/BuyProduct")
	public String ShowBuyProduct(@RequestParam("id") long id, Model model, RedirectAttributes attributes) {
		if (session.getAttribute("loggedInMerchant") == null) {
			attributes.addFlashAttribute("error", "Session Expired ⚠️");
			return "redirect:/merchantLogin";
		}

		Products product = productsRepo.findById(id).orElseThrow();
		model.addAttribute("razorpayKeyId", "rzp_live_Io1s9ctQtD0G1b");

		model.addAttribute("product", product);
		return "Merchant/BuyProduct";
	}

	@GetMapping("/create-order")
	@ResponseBody
	public Map<String, Object> createRazorpayOrder(@RequestParam long productId, @RequestParam int quantity) {
		Map<String, Object> data = new HashMap<>();
		try {
			Products product = productsRepo.findById(productId).orElseThrow();
//			int amount = product.getPricePerUnit().multiply(BigDecimal.valueOf(quantity)).intValue();
			int amount = (int) (product.getPricePerUnit()*quantity);
			com.razorpay.Order razorOrder = paymentService.createRazorpayOrder(amount);

			data.put("orderId", razorOrder.get("id"));
			data.put("razorpayKeyId", "rzp_live_Io1s9ctQtD0G1b");
			data.put("amount", amount * 100); // paise
			data.put("currency", "INR");
		} catch (Exception e) {
			data.put("error", e.getMessage());
		}
		return data;
	}

	@PostMapping("/verify_payment")
	public String verifyPayment(@RequestParam("paymentId") String paymentId,
								@RequestParam("orderId") String razorpayOrderId, 
								@RequestParam("signature") String signature,
								@RequestParam("productId") long productId, 
								@RequestParam("buyQuantity") int quantity, 
								Model model, RedirectAttributes attributes) {
		try {
			Users merchant = (Users) session.getAttribute("loggedInMerchant");
			Products product = productsRepo.findById(productId).orElseThrow();

			// Save Order
			Orders order = new Orders();
			order.setProductName(product.getProductName());
			order.setPricePerUnit(product.getPricePerUnit());
			order.setQuantity(quantity);
			order.setFarmer(product.getFarmer());
			order.setMerchant(merchant);
			order.setOrderStatus(OrderStatus.CONFIRMED);
			order.setOrderDate(LocalDateTime.now());
			orderRepo.save(order);

			// Save Payment
			Payment payment = new Payment();
			payment.setOrder(order);

			long transactionId = System.currentTimeMillis();

			payment.setTransactionId(transactionId);
			payment.setPayId(paymentId);
			payment.setAmount(product.getPricePerUnit()*quantity);
			payment.setPaymentMode("Online");
			payment.setPaymentDate(LocalDateTime.now());

			paymentRepo.save(payment);

			// Update Quantity
			if (product != null) {
				int remainingQty = (int) (product.getQuantity() - order.getQuantity());
				if (remainingQty <= 0) {
					remainingQty = 0;
					product.setStatus(ProductStatus.AVAILABLE);
				}
				product.setQuantity(remainingQty);

				productsRepo.save(product);
			}

//			sendAutoEmail.SendOrderConfirmationEmail(order);

			attributes.addFlashAttribute("msg", true);
			attributes.addFlashAttribute("transactionId", transactionId);
			attributes.addFlashAttribute("quantity", quantity);

			return "redirect:/Merchant/BuyProduct?id=" + productId;
		} catch (Exception e) {
			attributes.addFlashAttribute("error", "Payment verification failed: " + e.getMessage());
			return "redirect:/Merchant/BuyProduct?id=" + productId;
		}
	}
	
	@GetMapping("/MyOrders")
	public String ShowMyOrders(Model model) {
		
		Users merchant = (Users) session.getAttribute("loggedInMerchant");
		List<Orders> orderList = orderRepo.findAllByMerchant(merchant);
		model.addAttribute("orderList", orderList);
		return "Merchant/MyOrders";
	}
	
}
