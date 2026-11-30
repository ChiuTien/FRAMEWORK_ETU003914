package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.MethodMap;

public class ControllerServlet extends HttpServlet {

    Map<MethodMap, Method> listMethods = new HashMap<>();

    @SuppressWarnings("unchecked")
    @Override 
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        Object mapping = context.getAttribute("mapping");
        if(mapping != null && mapping instanceof Map) {
            listMethods = (Map<MethodMap, Method>) mapping;
        } else {
            listMethods = new HashMap<>();
        }
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse rep) 
    throws ServletException, IOException {
        String requestUri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String url = requestUri.substring(contextPath.length());

        String httpMethod = req.getMethod();

        MethodMap key = new MethodMap(url,httpMethod);

        rep.setContentType("text/plain");
        rep.setCharacterEncoding("UTF-8");

        PrintWriter out = rep.getWriter();

        Method methode = listMethods.get(key);


        if (methode != null) {

            out.println("Route trouvée");
            out.println("----------------");
            out.println("URL : " + url);
            out.println("HTTP : " + httpMethod);
            out.println("Classe : " + methode.getDeclaringClass().getName());
            out.println("Méthode : " + methode.getName());

            try {
                Object controller = methode.getDeclaringClass()
                        .getDeclaredConstructor()
                        .newInstance();
                Object retour = methode.invoke(controller);
                out.println("Retour = " + retour);
            } catch (Exception e) {
                throw new ServletException(e);
            }

        } else {

            out.println("Route introuvable");
            out.println("-----------------");
            out.println("URL demandée : " + url);
            out.println("HTTP : " + httpMethod);

            out.println();
            out.println("Routes enregistrées :");

            for (Map.Entry<MethodMap, Method> entry : listMethods.entrySet()) {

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