package p20.e10insurance.e10insurance.Models;
 
import org.springframework.stereotype.Component;

@Component
public class ExtendedCustomer 
{    
 
    private String custId;   
    private String custFirst;
    private String custLast;   
    private String adduser;
    private String addusertime;
    private String addapp;
    private String updateuser;
    private String updateusertime;
    private String updateapp;

    private String appId;
    private String custEmail;
    private String custPhone;
    private String custPassword;
    private String custAddr1;
    private String custAddr2;
    private String custCity;
    private String custState;
    private String custZip;
    
    private String ClaimIdNumber;  
    private String ClaimDescription;   
    private String PatientFirst;
    private String PatientLast; 
    private String ClaimStatus;
    private String ClaimType;
    private String Service; 
    private String PlanId;

    private String cadduser;
    private String caddusertime;
    private String caddapp;
    private String cupdateuser;
    private String cupdateusertime;
    private String cupdateapp;
    private String show;
    private boolean claimsPresent;

    ExtendedCustomer()
    { 

    }
    public boolean getClaimsPresent()
    {
        return this.claimsPresent;
    }
    public void setClaimsPresent(boolean value)
    {
        this.claimsPresent = value;
    }

    public String getShow()
    {
        return this.show;
    }

    public void setShow(String value)
    {
        this.show = value;
    }
    

    public String getCustId() {
        return custId;
    }

    public void setCustId(String custId) {
        this.custId = custId;
    }
 
    public String getCustFirst()
    {
        return custFirst;
    }

    public void setCustFirst(String custFirst)
    {
        this.custFirst = custFirst;
    }

    public String getCustLast()
    {
        return custLast;
    }

    public void setCustLast(String custLast)
    {
        this.custLast = custLast;
    }   

    public String getAddUser()
    {
        return adduser;
    }

    public void setAddUser(String AddUser)
    {
        this.adduser = AddUser;
    }

    public String getAddUserTime()
    {
        return addusertime;
    }

    public void setAddUserTime(String AddUserTime)
    {
        this.addusertime = AddUserTime;
    }

    public String getAddApp()
    {
        return this.addapp;
    }

     public void setAddApp(String AddApp)
    {
        this.addapp = AddApp;
    }

   
    public String getUpdateUser()
    {
        return updateuser;
    }

    public void setUpdateUser(String UpdateUser)
    {
        this.updateuser = UpdateUser;
    }

    public String getUpdateUserTime()
    {
        return updateusertime;
    }

    public void setUpdateUserTime(String UpdateUserTime)
    {
        this.updateusertime = UpdateUserTime;
    }

  
      public String getUpdateApp()
    {
        return updateapp;
    }

     public void setUpdateApp(String UpdateApp)
    {
        this.updateapp = UpdateApp;
    } 


     /* =========== claim ================= */

     
    public String getClaimIdNumber()
    {
        return ClaimIdNumber;
    }

    public void setClaimIdNumber(String ClaimIdNumber)
    {
        this.ClaimIdNumber = ClaimIdNumber;
    } 
    
    public String getClaimDescription()
    {
        return ClaimDescription;
    }

    public void setClaimDescription(String ClaimDescription)
    {
        this.ClaimDescription = ClaimDescription;
    }
 
    
    public String getPatientFirst()
    {
        return this.PatientFirst;
    }

    public void setPatientFirst(String patientFirst)
    {
        this.PatientFirst = patientFirst;
    } 

    
    public String getPatientLast()
    {
        return this.PatientLast;
    }

    public void setPatientLast(String patientLast)
    {
        this.PatientLast = patientLast;
    } 
    
    public String getClaimStatus()
    {
        return this.ClaimStatus;
    }

    public void setClaimStatus(String ClaimStatus)
    {
        this.ClaimStatus = ClaimStatus;
    } 

     
    public String getClaimType()
    {
        if (this.ClaimType == null)
        {
            return "";
        }
        return this.ClaimType;
    }

    public void setClaimType(String ClaimType)
    {
        this.ClaimType = ClaimType;
    } 
    
    public String getService()
    {
        return this.Service;
    }

    public void setService(String Service)
    {
        this.Service = Service;
    }

    
 
    public String getPlanId()
    {
        return PlanId;
    }

    public void setPlanId(String PlanId)
    {
        this.PlanId = PlanId;
    }

    
    public String getCAddUser()
    {
        return cadduser;
    }

    public void setCAddUser(String CAddUser)
    {
        this.cadduser = CAddUser;
    }

    public String getCAddUserTime()
    {
        return caddusertime;
    }

    public void setCAddUserTime(String CAddUserTime)
    {
        this.caddusertime = CAddUserTime;
    }

    public String getCAddApp()
    {
        return caddapp;
    }

     public void setCAddApp(String CAddApp)
    {
        this.caddapp = CAddApp;
    }

   
    public String getCUpdateUser()
    {
        return cupdateuser;
    }

    public void setCUpdateUser(String CUpdateUser)
    {
        this.cupdateuser = CUpdateUser;
    }

    public String getCUpdateUserTime()
    {
        return cupdateusertime;
    }

    public void setCUpdateUserTime(String CUpdateUserTime)
    {
        this.cupdateusertime = CUpdateUserTime;
    }

  
      public String getCUpdateApp()
    {
        if (cupdateapp == null)
            return "";

            
        return cupdateapp;
    }

     public void setCUpdateApp(String CUpdateApp)
    {
        this.cupdateapp = CUpdateApp;
    } 


    public String getAppId()
    {
        return appId;
    }

     public void setAppId(String appId)
    {
        this.appId = appId;
    } 

    public String getCustEmail()
    {
        return custEmail;
    }

     public void setCustEmail(String custEmail)
    {
        this.custEmail = custEmail;
    } 

    public String getCustPhone()
    {
        return custPhone;
    }

     public void setCustPhone(String custPhone)
    {
        this.custPhone = custPhone;
    } 

    public String getCustPassword()
    {
        return custPassword;
    }

     public void setCustPassword(String custPassword)
    {
        this.custPassword = custPassword;
    } 

    public String getCustAddr1()
    {
        return custAddr1;
    }

     public void setCustAddr1(String custAddr1)
    {
        this.custAddr1 = custAddr1;
    } 

    public String getCustAddr2()
    {
        return custAddr2;
    }

     public void setCustAddr2(String custAddr2)
    {
        this.custAddr2 = custAddr2;
    } 

    public String getCustCity()
    {
        return custCity;
    }

     public void setCustCity(String custCity)
    {
        this.custCity = custCity;
    } 

    
    public String getCustState()
    {
        return custState;
    }

     public void setCustState(String custState)
    {
        this.custState = custState;
    } 

    public String getCustZip()
    {
        return custZip;
    }

     public void setCustZip(String custZip)
    {
        this.custZip = custZip;
    } 
}
    