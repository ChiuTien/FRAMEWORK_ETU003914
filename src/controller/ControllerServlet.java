package controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;

import annotation.Json;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import utils.MethodMap;
import view.ViewModel;

public class ControllerServlet extends HttpServlet {

    Map<MethodMap, Method> listMethods = new HashMap<>();

    private String prefixe;
    private String suffixe;

    @SuppressWarnings("unchecked")
    @Override 
    public void init() throws ServletException {
        ServletContext context = getServletContext();
        Object mapping = context.getAttribute("mapping");

        prefixe = context.getInitParameter("prefixe");
        suffixe = context.getInitParameter("suffixe");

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
        if(mapping instanceof Map) {
            listMethods = (Map<MethodMap, Method>) mapping;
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
            routeNonTrouver(rep, url, httpMethod);
            return;
        }

        try {
            Object controller = methode.getDeclaringClass().getDeclaredConstructor().newInstance();
            Object retour = methode.invoke(controller, resolveArgument(methode,req,rep));

            if(methode.isAnnotationPresent(Json.class)) {
                reponseJson(rep, retour);
            } else if(retour instanceof ViewModel) {
                reponseVue(req, rep, (ViewModel)retour);
            } else {
                reponseText(rep, retour);
            }
        } catch (Exception e) {
            throw new ServletException(e);
        }

    }

    private  Object[] resolveArgument(Method methode, HttpServletRequest req, HttpServletResponse rep) 
    throws Exception {
        Parameter[] parameters = methode.getParameters();
        Object[] arguments = new Object[parameters.length];

        for(int index = 0; index < parameters.length; index++) {
            Class<?> type = parameters[index].getType();
            if(type == HttpServletRequest.class) {
                arguments[index] = req;
            } else if(type == HttpServletResponse.class) {
                arguments[index] = rep;
            } else {
                String name = parameters[index].getName();
                String value = req.getParameter(name);
                arguments[index] = convertParameter(name,value,type);
            }
        }
        return  arguments;
    }

    private Object convertParameter(String name, String value, Class<?> type) 
    throws Exception {
        if(value == null) {
            if(type.isPrimitive()) {
                throw new ServletException("Parametre obligatoire absent : "+name);
            }
            return null;
        }
        try {
            if(type == String.class) {
                return value;
            }
            if(type == int.class || type == Integer.class) {
                return  Integer.valueOf(value);
            }
            if(type == long.class || type == Long.class) {
                return Long.valueOf(value);
            }
            if(type == double.class || type == Double.class) {
                return Double.valueOf(value);
            }
            if(type == boolean.class || type == Boolean.class) {
                return  Boolean.valueOf(value);
            }
        } catch(NumberFormatException exception) {
            throw new ServletException("Valeur invalide pour le paramètre " + name, exception);
        }
        throw new ServletException("Type de paramètre non supporté : " + type.getName());
    }

    private void routeNonTrouver(HttpServletResponse rep, String url, String httpMethod)
    throws IOException {    
        rep.setStatus(HttpServletResponse.SC_NOT_FOUND);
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
    }

    private void reponseJson(HttpServletResponse rep, Object retour)
    throws IOException {
        rep.setStatus(HttpServletResponse.SC_OK);
        rep.setContentType("application/json");
        rep.setCharacterEncoding("UTF-8");

        ObjectMapper mapper = new ObjectMapper();

        String json = mapper.writeValueAsString(retour);

        PrintWriter out = rep.getWriter();
        out.print(json);
    }

    private void reponseText(HttpServletResponse response,
            Object retour) throws IOException {

        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType("text/plain;charset=UTF-8");
        response.getWriter().println(retour == null ? "" : retour);
    }

    private void reponseVue(HttpServletRequest request,
            HttpServletResponse response,
            ViewModel ViewModel) throws ServletException, IOException {

        if (ViewModel.getAttributes() != null) {
            for (Map.Entry<String, Object> entry : ViewModel.getAttributes().entrySet()) {
                request.setAttribute(entry.getKey(), entry.getValue());
            }
        }

        String jsp = prefixe + ViewModel.getView() + suffixe;
        System.out.println("Forward vers : " + jsp);

        if (getServletContext().getResource(jsp) == null) {
            throw new ServletException(
                    "La vue JSP '" + jsp + "' est introuvable.\n"
                            + "Vérifiez que le fichier existe dans : src/main/webapp" + jsp);
        }

        response.setStatus(HttpServletResponse.SC_OK);
        forwardToJsp(request, response, jsp);
    }

    private void forwardToJsp(HttpServletRequest request,
            HttpServletResponse response,
            String jsp) throws ServletException, IOException {
        RequestDispatcher dispatcher = getServletContext().getNamedDispatcher("jsp");
        if (dispatcher == null) {
            throw new ServletException("Le servlet JSP de Tomcat est introuvable");
        }
        HttpServletRequest jspRequest = new HttpServletRequestWrapper(request) {
            @Override
            public String getRequestURI() {
                return getContextPath() + jsp;
            }

            @Override
            public String getServletPath() {
                return jsp;
            }

            @Override
            public String getPathInfo() {
                return null;
            }
        };
        dispatcher.forward(jspRequest, response);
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