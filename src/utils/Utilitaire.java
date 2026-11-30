package utils;

import java.io.File;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import annotation.UrlMap;


public class Utilitaire {

    public List<Class<?>> getClasseAnnoter(String nomPackage, Class<? extends Annotation> annotation) throws Exception {
        List<Class<?>> classesAnnotees = new ArrayList<>();

        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();

        String cheminPackage = nomPackage.replace('.', '/');

        URL urlPackage = classLoader.getResource(cheminPackage);

        if(urlPackage == null) {
            throw new Exception("Package introuvable: "+ nomPackage);
        }

        File dossierPackage = new File(urlPackage.toURI());
        File[] fichiers = dossierPackage.listFiles();

        if(fichiers == null) {
            return classesAnnotees;
        }

        for (File file : fichiers) {
            if (!file.isFile() || !file.getName().endsWith(".class")) {
                continue;
            }
            String nomClasse = nomPackage+"."+file.getName().replace(".class", "");

            Class<?> classe = Class.forName(nomClasse);
            if (classe.isAnnotationPresent(annotation)) {
                classesAnnotees.add(classe);
            }
        }
        return  classesAnnotees;
    }

    public Map<MethodMap, Method> getMappingMethod(String nomPackage, Class<? extends Annotation> annotation)
    throws Exception {
        Map<MethodMap, Method> mapping = new HashMap<>();

        List<Class<?>> classes = getClasseAnnoter(nomPackage,annotation);

        for(Class<?> classe : classes) {
            for(Method methode : classe.getMethods()) {
                if(methode.isAnnotationPresent(UrlMap.class)) {
                    MethodMap key = new MethodMap(methode.getAnnotation(UrlMap.class));
                    if(mapping.containsKey(key)) {
                        Method met = mapping.get(key);
                        throw new Exception(
                            "Route '" + key.getMethod() + " " + key.getUrl()
                            + "' déjà déclarée dans "
                            + met.getDeclaringClass().getName()
                            + "." + met.getName()
                            + " et "
                            + classe.getName()
                            + "." + methode.getName()
                        );
                    }
                    mapping.put(key,methode);
                }
            }
        }
        return mapping;
    }

}
