package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.Utilitaire;

public class ControllerServlet extends HttpServlet {

    Map<String, Method> listMethods = new HashMap<>();

    @Override 
    public void init() throws ServletException {
        String packageName = getServletConfig().getInitParameter("controller-package");
        Utilitaire util = new Utilitaire();
        try {
            listMethods = util.getMapping(packageName, annotation.Controller.class);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse rep) 
    throws ServletException, IOException {
        String url = req.getRequestURI();
        String context = req.getContextPath();
        String mapping = url.substring(context.length());

        rep.setContentType("text/plain");
        rep.setCharacterEncoding("UTF-8");

        PrintWriter out = rep.getWriter();

        Method methode = listMethods.get(mapping);

        if(methode != null) {
            out.println("URL trouvee: "+mapping);
            out.println("Classe: "+methode.getDeclaringClass().getName());
            out.println("Methode: "+methode.getName());
        } else {
            out.println("URL non trouvée : " + mapping);
            out.println();
            out.println("URLs disponibles :");

            for (Map.Entry<String, Method> entry : listMethods.entrySet()) {
                out.println(entry.getKey()
                        + " -> "
                        + entry.getValue().getDeclaringClass().getSimpleName()
                        + "."
                        + entry.getValue().getName());
            }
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