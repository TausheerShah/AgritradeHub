package com.myproject.AgritradeHub.Controller;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.AgritradeHub.Model.Orders;
import com.myproject.AgritradeHub.Model.Orders.OrderStatus;
import com.myproject.AgritradeHub.Model.ProductCategory;
import com.myproject.AgritradeHub.Model.Products;
import com.myproject.AgritradeHub.Model.Products.ProductStatus;
import com.myproject.AgritradeHub.Model.Users;
import com.myproject.AgritradeHub.Repository.OrderRepositiory;
import com.myproject.AgritradeHub.Repository.PaymentRepositiory;
import com.myproject.AgritradeHub.Repository.ProductCategoryRepository;
import com.myproject.AgritradeHub.Repository.ProductsRepositiory;
import com.myproject.AgritradeHub.Repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Farmer")
public class FarmerController {
	
	@Autowired
	private HttpSession session;

    @Autowired
    private UserRepository userRepo;

	@Autowired
    private ProductCategoryRepository productCategoryRepo;
    
    @Autowired
    private ProductsRepositiory productsRepo;
    
    @Autowired
    private OrderRepositiory orderRepo;
    
    @Autowired
    private PaymentRepositiory paymentRepo;

    @GetMapping("/FarmerDashboard")
    public String ShowFarmerDashboard(Model model) {
   	if(session.getAttribute("loggedInFarmer") == null)
       {
           return "redirect:/farmerLogin";
       }

       Users farmer = (Users) session.getAttribute("loggedInFarmer");
       model.addAttribute("totalProducts", productsRepo.countByFarmer(farmer));
       model.addAttribute("totalorders", orderRepo.countByFarmer(farmer));
       model.addAttribute("completeOrders", orderRepo.countByFarmerAndOrderStatus(farmer, OrderStatus.DELIVERED));
       model.addAttribute("CancelledOrders", orderRepo.countByFarmerAndOrderStatus(farmer, OrderStatus.CANCELLED));
        return "Farmer/FarmerDashboard";
    }
    @GetMapping("/ChangePassword")
public String ShowChangePassword(HttpSession session) {
    if (session.getAttribute("loggedInFarmer") == null) {
        return "redirect:/farmerLogin";
    }
    return "Farmer/ChangePassword";
}
     @PostMapping("/ChangePassword")
    public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
        try {
            String oldPass = request.getParameter("oldPassword");
            String newpass = request.getParameter("newPassword");
            String confirmPass = request.getParameter("confirmPassword");

            if (!newpass.equals(confirmPass)) {
                attributes.addFlashAttribute("msg", "New Password and Confirm Password are not Same");
                return "redirect:/Farmer/ChangePassword";
            }

            Users farmer = (Users) session.getAttribute("loggedInFarmer");
            if (oldPass.equals(farmer.getPassword())) {
                farmer.setPassword(confirmPass);
                userRepo.save(farmer);
                session.removeAttribute("loggedInFarmer");
                attributes.addFlashAttribute("msg", "Password Successfully Change");
                return "redirect:/farmerLogin";
            } else {
                attributes.addFlashAttribute("msg", "Invalid Old Password");
            }

            return "redirect:/Farmer/ChangePassword";
        } catch (Exception e) {
            attributes.addFlashAttribute("msg", "Error :" + e.getMessage());
            return "redirect:/Farmer/ChangePassword";
        }
    }

    @GetMapping("/logout")
    private String Logout(RedirectAttributes attributes){
        session.removeAttribute("loggedInFarmer");
        attributes.addFlashAttribute("msg", "You Logout Successfully");
        return "redirect:/farmerLogin";

    }

    @GetMapping("/EditProfile")
    public String ShowEditProfile(){
        return "Farmer/EditProfile";
    }

    @GetMapping("/enquiry")
    public String ShowEnquiry(){
        return "Farmer/Enquiry";
    }
    @GetMapping("/AddProducts")
    public String ShowAddProducts(Model model){
    	
        if(session.getAttribute("loggedInFarmer") == null)
        {
            return "redirect:/AddProducts";
            }
            List<ProductCategory> categories = productCategoryRepo.findAll();
            model.addAttribute("categories", categories);
		
			 Products product = new Products(); 
			 model.addAttribute("product", product);
			
            return "Farmer/AddProducts";
    }
     
    @PostMapping("/AddProducts")
    public String AddProduct(@ModelAttribute("product") Products product,@RequestParam("Image") MultipartFile file, RedirectAttributes attributes) {
    	try {
    		String storageFileName = "Product_Image" +System.currentTimeMillis()+ file.getOriginalFilename();
    		String uploadDir = "Public/Product_Image";
    		Path uploadPath = Paths.get(uploadDir);
    		
    		if(!Files.exists(uploadPath))
    		{
    			Files.createDirectories(uploadPath);
    		}
    		try(InputStream inputStream = file.getInputStream())
    		{
                Files.copy(inputStream, Paths.get(uploadDir + storageFileName), StandardCopyOption.REPLACE_EXISTING);
    		}
    		Users farmer =(Users) session.getAttribute("loggedInFarmer");
    		
    		product.setFarmer(farmer);
    		product.setProductImage(storageFileName);
    		product.setStatus(ProductStatus.AVAILABLE);
    		productsRepo.save(product);
    		attributes.addFlashAttribute("msg", " Products Successfully Added");
    		
    		return "redirect:/Farmer/AddProducts";
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			System.err.println("Error :" + e.getMessage());
			return "redirect:/Farmer/AddProducts";
		}
    }
    
    
    @GetMapping("/ManageProducts")
    public String ShowManageProducts(Model model){
        if(session.getAttribute("loggedInFarmer") == null)
        {
            return "redirect:/farmerLogin";
            }
        	
        Users farmer = (Users) session.getAttribute("loggedInFarmer");
        List<Products> productList = productsRepo.findAllByFarmer(farmer);
        model.addAttribute("productList", productList);
        return "Farmer/ManageProducts";
    }
    
    @GetMapping("/ViewOrder")
    public String ShowViewOrder(Model model) {
    	
    	Users farmer = (Users) session.getAttribute("loggedInFarmer");
    	
    	List<Orders> orderList = orderRepo.findAllByFarmer(farmer);
    	model.addAttribute("orderList", orderList);
    	return "Farmer/ViewOrder";
    }
    
    @GetMapping("/ConfirmOrder")
    public String ConfirmOrder(@RequestParam("id") long  id,RedirectAttributes attributes) 
    {
        try {

            Orders order = orderRepo.findById(id).get();
            if(order.getOrderStatus().equals(Orders.OrderStatus.CONFIRMED)){
                order.setOrderStatus(Orders.OrderStatus.DELIVERED);
                orderRepo.save(order);
                attributes.addFlashAttribute("msg", "Order Status Successfully Updated");
            }

             return "redirect:/Farmer/ViewOrder";
        } catch (Exception e) {
            return "redirect:/Farmer/ViewOrder";
        }
    }

     @GetMapping("/CancelOrder")
    public String CancelOrder(@RequestParam("id") long  id,RedirectAttributes attributes) 
    {
        try {

            Orders order = orderRepo.findById(id).get();
            if(order.getOrderStatus().equals(Orders.OrderStatus.CONFIRMED)){
                order.setOrderStatus(Orders.OrderStatus.CANCELLED);
                orderRepo.save(order);
                attributes.addFlashAttribute("msg", "Order Status Successfully Updated");
            }

             return "redirect:/Farmer/ViewOrder";
        } catch (Exception e) {
            return "redirect:/Farmer/ViewOrder";
        }
    }

}
