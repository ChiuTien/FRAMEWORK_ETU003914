package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.Utilitaire;

public class ControllerServlet extends HttpServlet {

    List<String> listController = new ArrayList<>();

    @Override 
    public void init() throws ServletException {
        String packageName = getServletConfig().getInitParameter("controller-package");
        Utilitaire util = new Utilitaire();
        try {
            List<Class<?>> controllers = util.getClasseAnnoter(packageName, annotation.Controller.class);
            for (Class<?> class1 : controllers) {
                listController.add(class1.getName());
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse rep) 
    throws ServletException, IOException {
        StringBuffer url = req.getRequestURL();
        rep.setContentType("text/plain");
        rep.setCharacterEncoding("UTF-8");

        PrintWriter out = rep.getWriter();
        out.println(url);
        out.println("Classe Controller");

        for (String string : listController) {
            out.println(string);
        }
    }

    @Override 
    protected void doGet(HttpServletRequest req, HttpServletResponse rep) 
    throws IOException, ServletException {
        processRequest(req, rep);
    }

    @Override 
    protected void doPost(HttpServletRequest req, HttpServletResponse rep) 
    throws IOException, ServletException {
        processRequest(req, rep);
    }
}