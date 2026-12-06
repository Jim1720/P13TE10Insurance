package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

@Component
public class AuthRecord
{     
 
    private String UserId;
    private String LoginDateTime;
    private String Token;

    public void setUserId(String userId)
    {
        this.UserId = userId;
    } 
    
    public String getUserId()
    {
        return this.UserId;
    }

    
    public void setLoginDateTime(String loginDateTime)
    {
        this.LoginDateTime = loginDateTime;
    } 
    
    public String getLoginDateTime()
    {
        return this.LoginDateTime;
    }

    public void setToken(String token)
    {
        this.Token = token;
    }
    
    public String getToken()
    {
        return Token;
    }


}