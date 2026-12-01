package controller;

import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;


import annotation.Json;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import utils.MethodMap;
import view.ViewModel;

public class ControllerServlet extends HttpServlet {

    Map<MethodMap, Method> listMethods = new HashMap<>();

    private final Map<Class<?>,Object> controllers =  new HashMap<>();

    private String prefixe;
    private String suffixe;

    @SuppressWarnings("unchecked")
    @Override 
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        Object mapping = context.getAttribute("mapping");

        listMethods = mapping instanceof Map
                        ? (Map<MethodMap, Method>)mapping
                        : new HashMap<>();

        prefixe = ServletUtil.prefixe(context.getInitParameter("prefixe"));
        suffixe = context.getInitParameter("suffixe");

        String uploadPath = context.getInitParameter("upload-path");

        if(uploadPath != null && !uploadPath.isBlank()) {
            try {
                Files.createDirectories(Path.of(uploadPath));
            } catch(IOException exception) {
                throw new ServletException("Impossible de creer le repertoire d'upload "+uploadPath,exception);
            }
        }

        if(prefixe == null || prefixe.isBlank()) {
            prefixe = "/WEB-INF/views/";
        } else if(!prefixe.startsWith("/")) {
            prefixe = "/"+prefixe;
        }
        if(!prefixe.endsWith("/")) {
            prefixe += "/";
        }
        if(suffixe == null) {
            suffixe = ".jsp";
        }
    }

    private void processRequest(HttpServletRequest req, HttpServletResponse rep) 
    throws ServletException, IOException {
        String requestUri = req.getRequestURI();
        String contextPath = req.getContextPath();
        String url = requestUri.substring(contextPath.length());

        if(!url.startsWith("/")) {
            url = "/"+url;
        }
        if(url.length() > 1 && url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }

        String httpMethod = req.getMethod().toUpperCase();

        MethodMap key = new MethodMap(url,httpMethod);

        Method methode = listMethods.get(key);

        if(methode == null) {
            ServletUtil.routeNotFound(rep, url, httpMethod, listMethods);
            return;
        }

        if(!ServletUtil.isAuthorized(methode, req)) {
            ServletUtil.unauthorized(rep);
            return;
        }

        try {
            Object controller = controller(methode.getDeclaringClass());
            Object[] arguments = ServletUtil.arguments(methode, req, rep);
            Object retour;
            try {
                retour = methode.invoke(controller, arguments);
            } finally {
                ServletUtil.saveSession(arguments);
            }
            if(methode.isAnnotationPresent(Json.class)) {
                ServletUtil.json(rep, retour);
            } else if(retour instanceof ViewModel view) {
                ServletUtil.view(getServletContext(), req, rep, view, prefixe, suffixe);
            } else {
                ServletUtil.text(rep, retour);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }

    }

    private Object controller(Class<?> controllerClass) throws ReflectiveOperationException {
        synchronized(controllers) {
            Object isntance = controllers.get(controllerClass);
            if(isntance == null) {
                isntance = controllerClass.getDeclaredConstructor().newInstance();
                controllers.put(controllerClass, isntance);
            }
            return isntance;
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