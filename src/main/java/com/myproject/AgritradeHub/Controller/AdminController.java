package com.myproject.AgritradeHub.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.AgritradeHub.Model.Enquiry;
import com.myproject.AgritradeHub.Model.Payment;
import com.myproject.AgritradeHub.Model.ProductCategory;
import com.myproject.AgritradeHub.Model.Users;
import com.myproject.AgritradeHub.Model.Users.UserRole;
import com.myproject.AgritradeHub.Model.Users.UserStatus;
import com.myproject.AgritradeHub.Repository.EnquiryRepositiory;
import com.myproject.AgritradeHub.Repository.PaymentRepositiory;
import com.myproject.AgritradeHub.Repository.ProductCategoryRepository;
import com.myproject.AgritradeHub.Repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Admin")
public class AdminController {

    @Autowired
    private HttpSession session;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private EnquiryRepositiory enquiryRepo;

    @Autowired
    private ProductCategoryRepository categoryRepo;
    
    @Autowired
    private PaymentRepositiory paymentRepo;

    @GetMapping("/AdminDashboard")
    public String ShowAdminDashboard() {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/adminLogin";
        }
        return "Admin/AdminDashboard";
    }

     @GetMapping("/EditProfile")
    public String ShowEditProfile(){
        return "Admin/EditProfile";
    }
    @GetMapping("/ManageFarmer")
    public String ShowManageFarmer(Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/adminLogin";
        }

        List<Users> farmerList = userRepo.findAllByRole(UserRole.FARMER);
        model.addAttribute("farmerList", farmerList);

        return "Admin/ManageFarmer";
    }

    @GetMapping("/DeleteFarmer")
    public String DeleteFarmer(@RequestParam("id") long id,RedirectAttributes attributes) {
        userRepo.deleteById(id);
        attributes.addFlashAttribute("msg", "Farmer Deleted Successfully");
        return "redirect:/Admin/ManageFarmer";
    }

    @GetMapping("/ManageMerchant")
    public String ShowManageMerchant(Model model) {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/adminLogin";
        }
        List<Users> merchantList = userRepo.findAllByRole(UserRole.MERCHANT);
        model.addAttribute("merchantList", merchantList);
        return "Admin/ManageMerchant";
    }
    
    @GetMapping("/MerchantStatus")
    public String UpdateMerchantStatus(@RequestParam("id") long id,RedirectAttributes attributes) {
    	Users merchant = userRepo.findById(id).get();
    	if(merchant.getStatus().equals(UserStatus.PENDING))
    	{
    		merchant.setStatus(UserStatus.APPROVED);
    		userRepo.save(merchant);
    	}
    	else if(merchant.getStatus().equals(UserStatus.APPROVED)) {
    		merchant.setStatus(UserStatus.DISABLED);
    		userRepo.save(merchant);
    	}
    	else {
    		merchant.setStatus(UserStatus.APPROVED);
    		userRepo.save(merchant);
    	}
    	
    	attributes.addFlashAttribute("msg", merchant.getName()+" Status Succesfully Updated");
    	return "redirect:/Admin/ManageMerchant";
    }

    @GetMapping("/DeleteMerchant")
    public String DeleteMerchant(@RequestParam("id") long id,RedirectAttributes attributes) {
    	userRepo.deleteById(id);
        attributes.addFlashAttribute("msg", "Merchant deleted successfully");
        return "redirect:/Admin/ManageMerchant";
    }

    @GetMapping("/enquiry")
    public String showEnquiryPage(Model model) {

        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/adminLogin";
        }

        List<Enquiry> enquiryList = enquiryRepo.findAll();
        model.addAttribute("enquiryList", enquiryList);
        return "Admin/Enquiry";
    }
    
    @GetMapping("/DeleteEnquiry")
    public String DeleteEnquiry(@RequestParam("id") long id,RedirectAttributes attributes){
        enquiryRepo.deleteById(id);
        attributes.addFlashAttribute("msg", "Enquiry deleted successfully");
         return "redirect:/Admin/Enquiry";

    }

    @GetMapping("/ChangePassword")
    public String ShowChangePassword() {
        if (session.getAttribute("loggedInAdmin") == null) {
            return "redirect:/ChangePassword";
        }

        return "Admin/ChangePassword";
    }

    @PostMapping("/ChangePassword")
    public String ChangePassword(HttpServletRequest request, RedirectAttributes attributes) {
        try {
            String oldPass = request.getParameter("oldPassword");
            String newpass = request.getParameter("newPassword");
            String confirmPass = request.getParameter("confirmPassword");

            if (!newpass.equals(confirmPass)) {
                attributes.addFlashAttribute("msg", "New Password and Confirm Password are not Same");
                return "redirect:/Admin/ChangePassword";
            }

            Users admin = (Users) session.getAttribute("loggedInAdmin");
            if (oldPass.equals(admin.getPassword())) {
                admin.setPassword(confirmPass);
                userRepo.save(admin);
                session.removeAttribute("loggedInAdmin");
                attributes.addFlashAttribute("msg", "Password Successfully Change");
                return "redirect:/adminLogin";
            } else {
                attributes.addFlashAttribute("msg", "Invalid Old Password");
            }

            return "redirect:/Admin/ChangePassword";
        } catch (Exception e) {
            attributes.addFlashAttribute("msg", "Error :" + e.getMessage());
            return "redirect:/Admin/ChangePassword";
        }
    }

    @GetMapping("/logout")
    private String Logout(RedirectAttributes attributes) {
        session.removeAttribute("loggedInAdmin");
        attributes.addFlashAttribute("msg", "You Successfully Logout");
        return "redirect:/adminLogin";

    }

    @GetMapping("/AddCategory")
    public String ShowAddCategory(Model model) {
        ProductCategory productDto = new ProductCategory();
        model.addAttribute("productDto", productDto);
        return "Admin/AddCategory";
    }

    @PostMapping("/AddCategory")
    public String AddCategory(@ModelAttribute("productDto") ProductCategory newprProductCategory,
            RedirectAttributes attributes) {
        try {
            categoryRepo.save(newprProductCategory);
            attributes.addFlashAttribute("msg", "Category Added Successfully");
             return "redirect:/Admin/AddCategory";
        } catch (Exception e) {
            return "redirect:/Admin/AddCategory";
        }
       
    }
    
    @GetMapping("/ViewOrder")
    public String ShowViewOrder(Model model) {
    	
    	List<Payment> orderList = paymentRepo.findAll();
    	model.addAttribute("orderList", orderList);
    	return "Admin/ViewOrder";
    }

}
