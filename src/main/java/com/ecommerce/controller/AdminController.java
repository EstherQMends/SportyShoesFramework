package com.ecommerce.controller;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.ModelMap;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;

import com.ecommerce.entity.Admin;
import com.ecommerce.entity.Category;
import com.ecommerce.entity.Product;
import com.ecommerce.entity.Purchase;
import com.ecommerce.entity.PurchaseItem;
import com.ecommerce.entity.User;

import com.ecommerce.service.AdminService;
import com.ecommerce.service.CategoryService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.PurchaseItemService;
import com.ecommerce.service.PurchaseService;
import com.ecommerce.service.UserService;

@Controller
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private ProductService productService;

    @Autowired
    private PurchaseService purchaseService;

    @Autowired
    private PurchaseItemService purchaseItemService;

    @Autowired
    private UserService userService;

    @RequestMapping(value = "/adminlogin", method = RequestMethod.GET)
    public String login(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        map.addAttribute("pageTitle", "ADMIN LOGIN");

        return "admin/login";
    }

    @RequestMapping(value = "/adminloginaction", method = RequestMethod.POST)
    public String loginAction(
            ModelMap map,
            javax.servlet.http.HttpServletRequest request,

            @RequestParam(value = "admin_id", required = true)
            String adminId,

            @RequestParam(value = "admin_pwd", required = true)
            String adminPwd) {

        Admin admin = adminService.authenticate(adminId, adminPwd);

        if (admin == null) {
            map.addAttribute("error", "Admin login failed");
            return "admin/login";
        }

        // store admin id in session
        HttpSession session = request.getSession();
        session.setAttribute("admin_id", admin.getID());

        return "admin/dashboard";
    }

    @RequestMapping(value = "/admindashboard", method = RequestMethod.GET)
    public String dashboard(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        // check if session is still alive
        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        map.addAttribute("pageTitle", "ADMIN DASHBOARD");

        return "admin/dashboard";
    }

    @RequestMapping(value = "/adminchangepassword", method = RequestMethod.GET)
    public String changePwd(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        // check if session is still alive
        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        Admin admin = adminService.getAdminById(
                (Long) session.getAttribute("admin_id"));

        map.addAttribute("admin", admin);
        map.addAttribute("pageTitle", "ADMIN CHANGE PASSWORD");

        return "admin/change-password";
    }

    @RequestMapping(value = "/adminchangepwdaction",
            method = RequestMethod.POST)
    public String updatePassword(
            ModelMap map,

            @RequestParam(value = "pwd", required = true)
            String pwd,

            @RequestParam(value = "pwd2", required = true)
            String pwd2,

            javax.servlet.http.HttpServletRequest request) {

        // check if session is still alive
        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        if (pwd == null || pwd2 == null
                || pwd.equals("") || pwd2.equals("")) {

            map.addAttribute("error",
                    "Error , Incomplete passwords submitted.");

            return "admin/change-password";
        }

        if (!pwd.equals(pwd2)) {

            map.addAttribute("error",
                    "Error , Passwords do not match.");

            return "admin/change-password";
        }

        Admin admin = adminService.getAdminById(
                (Long) session.getAttribute("admin_id"));

        admin.setAdminPwd(pwd);

        adminService.updatePwd(admin);

        return "admin/dashboard";
    }

    @RequestMapping(value = "/adminproducts",
            method = RequestMethod.GET)
    public String products(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        // check if session is still alive
        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        List<Product> list = productService.getAllProducts();

        // use a MAP to link category names to each product
        HashMap<Long, String> mapCats =
                new HashMap<Long, String>();

        for (Product product : list) {

            Category category =
                    categoryService.getCategoryById(
                            product.getCategoryId());

            if (category != null) {
                mapCats.put(product.getID(),
                        category.getName());
            }
        }

        map.addAttribute("list", list);
        map.addAttribute("mapCats", mapCats);

        map.addAttribute("pageTitle",
                "ADMIN SETUP PRODUCTS");

        return "admin/products";
    }

    @RequestMapping(value = "/admincategories",
            method = RequestMethod.GET)
    public String categories(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        List<Category> list =
                categoryService.getAllCategories();

        map.addAttribute("list", list);

        map.addAttribute("pageTitle",
                "ADMIN SETUP PRODUCT CATEGORIES");

        return "admin/categories";
    }

    @RequestMapping(value = "/adminmembers",
            method = RequestMethod.GET)
    public String members(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        HttpSession session = request.getSession();

        if (session.getAttribute("admin_id") == null) {
            return "admin/login";
        }

        List<User> list = userService.getAllUsers();

        map.addAttribute("list", list);

        map.addAttribute("pageTitle",
                "ADMIN BROWSE MEMBERS");

        return "admin/members";
    }

    @RequestMapping(value = "/adminlogout",
            method = RequestMethod.GET)
    public String logout(ModelMap map,
            javax.servlet.http.HttpServletRequest request) {

        HttpSession session = request.getSession();

        session.invalidate();

        return "admin/login";
    }
}
