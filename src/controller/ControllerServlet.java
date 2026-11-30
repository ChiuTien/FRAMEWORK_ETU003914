package controller;

import java.io.IOException;
import java.io.PrintWriter;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ControllerServlet extends HttpServlet {

    @Override 
    protected void doGet(HttpServletRequest req, HttpServletResponse rep) 
    throws IOException {
        PrintWriter out = rep.getWriter();
        out.println("Bonjour le monde");
    }

    @Override 
    protected void doPost(HttpServletRequest req, HttpServletResponse rep) 
    throws IOException {
        PrintWriter out = rep.getWriter();
        out.println("Bonjour le monde");
    }
}