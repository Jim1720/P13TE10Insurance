package p20.e10insurance.e10insurance.Models;

import org.springframework.stereotype.Component;

@Component
public class FieldControl {
    
    private String FieldSetting = "";

    public FieldControl()
    {
        
    }


    public void  setFieldSetting(String fieldSetting)
    {
        this.FieldSetting = fieldSetting;
    }

    public String getFieldSetting()
    {
        return this.FieldSetting;
    }

}
