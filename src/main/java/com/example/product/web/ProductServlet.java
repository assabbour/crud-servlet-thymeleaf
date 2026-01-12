package com.example.product.web;

import com.example.product.dao.ProductDao;
import com.example.product.model.Product;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.ServletContextTemplateResolver;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/products")
public class ProductServlet extends HttpServlet {

    private ProductDao productDao = new ProductDao();
    private TemplateEngine templateEngine;   // <- moteur Thymeleaf partagé

    @Override
    public void init() throws ServletException {
        // ATTENTION : constructeur SANS argument
        ServletContextTemplateResolver resolver = new ServletContextTemplateResolver();

        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML5");
        resolver.setCharacterEncoding("UTF-8");

        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");
        if (action == null) action = "list";

        try {
            if ("new".equals(action)) {
                showForm(req, resp, new Product(), "create");
            } else if ("edit".equals(action)) {
                Long id = Long.valueOf(req.getParameter("id"));
                Product p = productDao.findById(id);
                showForm(req, resp, p, "update");
            } else if ("delete".equals(action)) {
                Long id = Long.valueOf(req.getParameter("id"));
                productDao.delete(id);
                resp.sendRedirect(req.getContextPath() + "/products");
            } else {
                listProducts(req, resp);
            }
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        String name = req.getParameter("name");
        Double price = Double.valueOf(req.getParameter("price"));

        try {
            if ("create".equals(action)) {
                productDao.create(new Product(null, name, price));
            } else if ("update".equals(action)) {
                Long id = Long.valueOf(req.getParameter("id"));
                productDao.update(new Product(id, name, price));
            }
            resp.sendRedirect(req.getContextPath() + "/products");
        } catch (SQLException e) {
            throw new ServletException(e);
        }
    }

    private void listProducts(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        WebContext ctx = new WebContext(req, resp, getServletContext(), req.getLocale());
        try {
            List<Product> products = productDao.findAll();
            ctx.setVariable("products", products);
            templateEngine.process("products", ctx, resp.getWriter());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void showForm(HttpServletRequest req, HttpServletResponse resp,
                          Product product, String action)
            throws IOException {

        WebContext ctx = new WebContext(req, resp, getServletContext(), req.getLocale());
        ctx.setVariable("product", product);
        ctx.setVariable("action", action);
        templateEngine.process("product-form", ctx, resp.getWriter());
    }
}
