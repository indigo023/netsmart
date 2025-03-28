package netsmart.sys.filter;


import org.apache.log4j.Logger;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class FileCheckFilter extends OncePerRequestFilter {
    private final Logger logger = Logger.getLogger(FileCheckFilter.class.getName());

    @Override
    protected void doFilterInternal(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, FilterChain filterChain) throws ServletException, IOException {
        String url = httpServletRequest.getRequestURI();
        if (url.contains("/temp/"))
            httpServletResponse.setHeader("Access-Control-Allow-Origin", "*");
        filterChain.doFilter(httpServletRequest, httpServletResponse);
    }
}