package com.myproject.AgritradeHub.Controller;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.myproject.AgritradeHub.Model.Enquiry;
import com.myproject.AgritradeHub.Model.Users;
import com.myproject.AgritradeHub.Model.Users.UserRole;
import com.myproject.AgritradeHub.Model.Users.UserStatus;
import com.myproject.AgritradeHub.Repository.EnquiryRepositiory;
import com.myproject.AgritradeHub.Repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@Controller
public class MainController {
	
	@Autowired
	private UserRepository userRepo;
	
    @Autowired
	private EnquiryRepositiory enquiryRepo;

    @GetMapping("/")
    public String ShowIndex() {
        return "index";

    }

    @GetMapping("/about")
    public String ShowAbout() {
        return "about";
    }

    @GetMapping("/ContactUs")
    public String ShowContactUs(Model model) {
        Enquiry enquiry = new Enquiry();
        model.addAttribute("enquiry", enquiry);
        return "ContactUs";
    }

    @PostMapping("/ContactUs")
    public  String ContactUs(@ModelAttribute("enquiry") Enquiry enquiry) 
    {
        try {
            enquiry.setEnquiryDate(LocalDateTime.now());
            enquiryRepo.save(enquiry);
            return "redirect:/ContactUs";
            
        } catch (Exception e) {
        	return "redirect:/ContactUs";
        }
      
    }

    @GetMapping("/OurServices")
    public String ShowOurServices() {
        return "OurServices";
    }

//     we using userDto directly without using dto package or class
    @GetMapping("/FarmerRegistration")
    public String ShowFarmerRegitration(Model model) {
        Users userDto = new Users();
        model.addAttribute("userDto", userDto);
        return "FarmerRegistration";
    }

    // redirectAttributes used for dispaly the message
    @PostMapping("/FarmerRegistration")
    public String FarmerRegistration(@ModelAttribute("userDto") Users newUser,RedirectAttributes attributes) {
        try {
            newUser.setRole(UserRole.FARMER);
            newUser.setStatus(UserStatus.PENDING);
            newUser.setRegDate(LocalDateTime.now());
            userRepo.save(newUser);
            attributes.addFlashAttribute("msg", "Registration Successfull");
            return "redirect:/FarmerRegistration";

        } catch (Exception e) {
            attributes.addFlashAttribute("msg", "Error :"+ e.getMessage());
            return "redirect:/FarmerRegistration";
        }
    }

    // merchant registrations
   @GetMapping("/merchantregistration")
   public String ShowMerchantRegitration(Model model) {
    Users userDto = new Users();
    model.addAttribute("userDto", userDto);
   return "merchantregistration";
   }

   @PostMapping("/merchantregistration")
   public String MerchantRegistration(@ModelAttribute("userDto") Users newUser,RedirectAttributes attributes) {
    try {
        newUser.setRole(UserRole.MERCHANT);
        newUser.setStatus(UserStatus.PENDING);
        newUser.setRegDate(LocalDateTime.now());
        userRepo.save(newUser);
        attributes.addFlashAttribute("msg", "Registration Successfull");
        return "redirect:/merchantregistration";
        
    } catch (Exception e) {
        attributes.addFlashAttribute("msg", "Error :"+ e.getMessage());
            return "redirect:/FarmerRegistration";
    }
   }


    // farmer login page

    @GetMapping("/farmerLogin")
    public String ShowFarmerLogin()
    {
        return "farmerLogin";
    } 

    @PostMapping("/farmerLogin")
    public String FarmerLogin(HttpServletRequest request, RedirectAttributes attributes , HttpSession session)
    {
        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            if(!userRepo.existsByEmail(email))
            {
                attributes.addFlashAttribute("msg", "User doesn't Exits");
                return "redirect:/farmerLogin";
            }

            Users farmer = userRepo.findByEmail(email);

            if(password.equals(farmer.getPassword()) && farmer.getRole().equals(UserRole.FARMER))
            // {
            // 	  session.setAttribute("loggedInFarmer", farmer);
            //       return "redirect:/Farmer/FarmerDashboard";
            // }
            
            // else
            // {
            //     attributes.addFlashAttribute("msg", "Invalid user or Password");
            // }
             {
              if(farmer.getStatus().equals(UserStatus.PENDING))
              {
                attributes.addFlashAttribute("msg", "Your Account is Pending , wait for Admin Approval");
              }
               else if(farmer.getStatus().equals(UserStatus.DISABLED))
              {
                  attributes.addFlashAttribute("msg", "Your Account is Disabled 🚫 , please contact Admin");
              }
              else
              {
                  session.setAttribute("loggedInFarmer", farmer);
                  return "redirect:/Farmer/FarmerDashboard";
              }
             
            }
            else
            {
                attributes.addFlashAttribute("msg", "Invalid user or Password");
            }

            return "redirect:/farmerLogin";
            
        } catch (Exception e) {
            return "redirect:/farmerLogin";
        }
       
    }

    // admin login 
   
   @GetMapping("/adminLogin")
   public String ShowAdminLogin()
   {
    return "adminLogin";
   }

   @PostMapping("/adminLogin")
   public String AdminLogin(HttpServletRequest request, RedirectAttributes attributes, HttpSession session)
   {
    try {
        String email = request.getParameter("email");
            String password = request.getParameter("password");

            if(!userRepo.existsByEmail(email))
            {
                attributes.addFlashAttribute("msg", "User doesn't Exits");
                return "redirect:/adminLogin";
            }
           Users admin = userRepo.findByEmail(email);
           if(admin.getPassword().equals(password) && admin.getRole().equals(UserRole.ADMIN))
            {
        	   session.setAttribute("loggedInAdmin", admin);
                return "redirect:/Admin/AdminDashboard";
            }
            else
            {
                attributes.addFlashAttribute("msg", "Invalid user or Password");
            }
            return "redirect:/adminLogin";
        
    } catch (Exception e) {
        return "redirect:/adminLogin";
    }
   }

   @GetMapping("/merchantLogin")
   public String ShowMerchantLogin(){
    return "merchantLogin";
   }
   
    @PostMapping("/merchantLogin")
    public String MerchantLogin(HttpServletRequest request, RedirectAttributes attributes ,HttpSession session)
    {
        try {
            String email = request.getParameter("email");
            String password = request.getParameter("password");

            if(!userRepo.existsByEmail(email))
            {
                attributes.addFlashAttribute("msg", "User doesn't Exits");
                return "redirect:/merchantLogin";
            }

            Users merchant = userRepo.findByEmail(email);

            if(password.equals(merchant.getPassword()) && merchant.getRole().equals(UserRole.MERCHANT))
            {
              if(merchant.getStatus().equals(UserStatus.PENDING))
              {
                attributes.addFlashAttribute("msg", "Your Account is Pending , wait for Admin Approval");
              }
               else if(merchant.getStatus().equals(UserStatus.DISABLED))
              {
                  attributes.addFlashAttribute("msg", "Your Account is Disabled 🚫 , please contact Admin");
              }
              else
              {
                  session.setAttribute("loggedInMerchant", merchant);
                  return "redirect:/Merchant/MerchantDashboard";
              }
             
            }
            else
            {
                attributes.addFlashAttribute("msg", "Invalid user or Password");
            }

            return "redirect:/merchantLogin";
            
        } catch (Exception e) {
            return "redirect:/merchantLogin";
        }
       
    }

}

    



