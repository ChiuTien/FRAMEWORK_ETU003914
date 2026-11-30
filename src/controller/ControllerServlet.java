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
import view.ModelAndView;

public class ControllerServlet extends HttpServlet {

    Map<MethodMap, Method> listMethods = new HashMap<>();

    private String prefixe;
    private String suffixe;

    @SuppressWarnings("unchecked")
    @Override 
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        Object mapping = context.getAttribute("mapping");
        prefixe = "/WEB-INF/views/";
        suffixe = ".jsp";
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

        Method methode = listMethods.get(key);

        if(methode == null) {
            rep.setContentType("text/plain;charset=UTF-8");
            PrintWriter out = rep.getWriter();

            out.println("Route introuvable");
            out.println("-----------------");
            out.println("URL : " + url);
            out.println("Méthode HTTP : " + httpMethod);
            out.println();
            out.println("outes enregistrées :");
            for (Map.Entry<MethodMap, Method> entry : listMethods.entrySet()) {
                out.println(entry.getKey()
                        + " -> "
                        + entry.getValue().getDeclaringClass().getSimpleName()
                        + "."
                        + entry.getValue().getName());
            }
            return;
        }

        try {
            Object controller = methode.getDeclaringClass().getDeclaredConstructor().newInstance();
            Object retour = methode.invoke(controller);
            if(retour instanceof ModelAndView) {
                ModelAndView mv = (ModelAndView) retour;
                if(mv.getAttributes() != null) {
                    for (Map.Entry<String, Object> entry : mv.getAttributes().entrySet()) {
                        req.setAttribute(entry.getKey(), entry.getValue());
                    }   
                }
                String jsp = prefixe+mv.getView()+suffixe;
                System.out.println("Redirection vers: "+jsp);
                if(getServletContext().getResource(jsp) == null) {
                    throw new ServletException(
                        "La vue JSP "+jsp+" est introuvable \n"
                            +"Verifier que le fichier existe dans: src/webapp"+jsp
                    );
                }
                req.getRequestDispatcher(jsp).forward(req, rep);
                return ;
            }
            rep.setContentType("text/plain;charset=UTF-8");
            rep.getWriter().println(retour);
        } catch (Exception e) {
            throw new ServletException(e);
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