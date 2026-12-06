package p20.e10insurance.e10insurance.PassedParameters;

public class StampData {

    private String adjustedClaimIdNumber;
    private String adjustingClaimIdNumber;
    private String adjustmentDate;
    private String custId;  
    private String updateuser;
    private String updateusertime;
    private String updateapp;

    public String getAdjustedClaimIdNumber()
   {
        return adjustedClaimIdNumber;
    }
    public void setAdjustedClaimIdNumber(String claimId) 
    {
        this.adjustedClaimIdNumber = claimId;
    }

    public String getAdjustingClaimIdNumber()
    {
        return adjustingClaimIdNumber;
    }

    public void setAdjustingClaimIdNumber(String claimId)
    {
        this.adjustingClaimIdNumber = claimId;
    }

    public String getAdjustmentDate()
    {
        return adjustmentDate;
    }

    public void setAdjustmentDate(String adjustmentDate)
    {
        this.adjustmentDate = adjustmentDate;
    }

    public String getCustId()
    {
        return custId;
    }

    public void setCustId(String custId)
    {
        this.custId = custId;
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
    
    
}
