package com.douglasgd.peoplemanagement.interfaces.rest;

import com.douglasgd.peoplemanagement.shared.infrastructure.correlation.CorrelationContext;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
class CorrelationIdFilter implements Filter {
 private final CorrelationContext context; CorrelationIdFilter(CorrelationContext context){this.context=context;}
 @Override public void doFilter(ServletRequest request,ServletResponse response,FilterChain chain)throws IOException,ServletException { String supplied=((HttpServletRequest)request).getHeader("X-Correlation-ID"); UUID id; try{id=supplied==null?UUID.randomUUID():UUID.fromString(supplied);}catch(IllegalArgumentException e){id=UUID.randomUUID();} ((HttpServletResponse)response).setHeader("X-Correlation-ID",id.toString()); try { context.with(id,()->{try{chain.doFilter(request,response);}catch(IOException|ServletException e){throw new FilterFailure(e);}}); } catch (FilterFailure e) { if(e.getCause() instanceof IOException io) throw io; throw (ServletException)e.getCause(); } }
 private static final class FilterFailure extends RuntimeException { FilterFailure(Exception cause){super(cause);} }
}
