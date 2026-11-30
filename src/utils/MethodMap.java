package utils;

import java.util.Objects;

import annotation.UrlMap;

public class MethodMap {

    private  String url;
    private  String method;

    public MethodMap(String url, String method) {
        this.url = url;
        this.method = method;
    }

    public MethodMap(UrlMap urlMap) {
        this.url = urlMap.value();
        this.method = urlMap.method();
    }

    public String getUrl() {
        return url;
    }
    
    public String getMethod() {
        return method;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    @Override 
    public boolean equals(Object obj) {
        if(this == obj) {
            return  true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        MethodMap other = (MethodMap) obj;

        return Objects.equals(url,other.url) && Objects.equals(method, other.method);
    }

    @Override 
    public int hashCode() {
        return Objects.hash(url,method);
    }

    @Override 
    public String toString() {
        return "MethodMap[url="+url+", method="+method+"]";
    }

}
