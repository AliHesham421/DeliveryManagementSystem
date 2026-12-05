package com.ali.deliverymanagementsystem.config;
import jakarta.servlet.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
@Component
public class PartnerRiderSessionInterceptor implements HandlerInterceptor {
 @Override public boolean preHandle(HttpServletRequest request,HttpServletResponse response,Object handler)throws Exception{
  String path=request.getRequestURI();
  if(path.matches("/api/partner-rider/(register/[^/]+|login/[^/]+|zones|session)"))return true;
  HttpSession s=request.getSession(false);
  if(s==null||s.getAttribute("partnerRiderId")==null||s.getAttribute("partnerRiderType")==null){
   response.sendError(401,"Please sign in first.");return false;
  }
  String required=path.contains("/partner/")?"partner":path.contains("/rider/")?"rider":null;
  if(required!=null&&!required.equals(s.getAttribute("partnerRiderType"))){
   response.sendError(403,"This page is not available for this account type.");return false;
  }
  return true;
 }
}
