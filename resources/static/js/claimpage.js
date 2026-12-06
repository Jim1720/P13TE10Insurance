 
    // claimpage.js

    /* important: all history handlers must return false to provent
       default browser action i.e. submit so click button logic can function properly.

    /*

    uses: claiom screen - show hide fields and buttons by type selcted
    changed* uses: history - store claim id to adjust
    uses: plan store plan value on submit buttons 

    initial test: check for existence of field on html if not claim, history
                 exit script. 

    */

    // Shows / Hides fields based on claim type
    // Populates drop down service list based on claim type 
    // communication: hiddenType field   
    //  #typebuttons = division tag where buttons will be placed

    // the event listeners for the combo boxes will be added
    // on claim page load and then unloaded later.
    
    // id="haveColors" to be defined. 


    // needed to use window.onLoad to get fields like
    window.onload = function() {

        // check if on claim, plan, or history screens. 

        var onClaimScreen = document.getElementById("typefields");
        var onPlanScreen = document.getElementById("selectedPlan");
        var onHistoryScreen = document.getElementById("onHistory");
        var onAdmAction = document.getElementById("actionscreen");
        var onUpdatScreen = document.getElementById("UpdateScreen");
        
        var onPlanListScreen = document.getElementById("PlanListScreen"); 
        var onServiceListScreen = document.getElementById("ServiceListScreen");

        var onCustomerList = document.getElementById("onCustomerList");

        var onPaymentList = document.getElementById("PaymentListScreen");

        var onSelectUserCustScreen = document.getElementById("SelectUserCustScreen");

        //var onStartScreen = document.getElementById("StartScreen");

        // which screens to style... id = useStyles is the signal.
        // make sure it has the useColor, hcolor, and labelColor fields
        // properly set... 
        var onStyledScreen = document.getElementById("FormStyleClass");

        //var applyLightModeEffects = document.getElementById("LightModeEffects");

        var okToRun = onClaimScreen || onPlanScreen || onHistoryScreen
                       || onAdmAction
                       || onUpdatScreen
                       || onPlanListScreen 
                       || onServiceListScreen
                       || onCustomerList
                       || onPaymentList
                       || onSelectUserCustScreen;
                       
        if(!okToRun)
        { 
            return;
        }  
 
        //console.log("running");

        /*if(applyLightModeEffects)
        { 
            console.log("apply light effects");
            // LightBean puts these colors in the elements 
            // this code transimits the colors to the css elements for 
            // screens. 

            let root = document.documentElement; 

            var headerColor = document.getElementById("headerColor").getAttribute("data-color"); 
            var literalColor = document.getElementById("literalColor").getAttribute("data-color"); 
            var messageColor = document.getElementById("messageColor").getAttribute("data-color"); 
            var bodyColor = document.getElementById("bodyColor").getAttribute("data-color"); 

            root.style.setProperty('--header-color', headerColor); 
            root.style.setProperty('--literal-color', literalColor);
            root.style.setProperty('--messsage-color', messageColor);  
            root.style.setProperty('--body-color', bodyColor); 

            if(onStartScreen) 
            { 
               console.log("onstart setting special colors.."); 
               var lightMode = (bodyColor == "white") ? "Light" : "Dark";
               console.log(bodyColor);
               console.log(lightMode);
               if(lightMode == "Dark")
               {
                    start1color = "white";
                    start2color = "gray";
               }
               if(lightMode == "Light")
               {
                    start1color = "blue";
                    start2color = "dodgerblue";
               }
               console.log("--start colors--");
               console.log(start1color);
               console.log(start2color);
               root.style.setProperty('--start1-color', start1color);  
               root.style.setProperty('--start2-color', start2color); 
               console.log("prop set completed.");
            }
        }*/
 

        if(onStyledScreen)
        {  
             
             /* set left margin for claim register and update screens */
             var claimMarginLeft = "5%";
             var registerMarginLeft = "8%";
             // for large screens 
             var claimMarginLeftLarge = "5%";
             var registerMarginLeftLarge = "36%";
             // sold/outline background margins keep screen centered.
             var sb_claimMarginLeft = "2%";
             var sb_registerMarginLeft = "2%";
             // large screens 
             var sb_claimMarginLeftLarge = "2%";
             var sb_registerMarginLeftLarge = "2%";
            debugger;
            //
            var marginLeft = ""; 
            var marginLeftForLarge = "";
            
            // this applies to the style classes bg-outline, bg-solid etc.
            //  changed to sbregistermarginleft for update screen to fit field on fewer rows in default style.
            marginLeft = (onClaimScreen) ? claimMarginLeft : registerMarginLeft;
            marginLeftForLarge = (onClaimScreen) ? claimMarginLeftLarge : registerMarginLeftLarge;

            // use window.onload to make sure parsing complete for 
            // this to work.
            let root = document.documentElement; 
            //
            var outline = "bg-outline";
            var solid = "bg-solid"; 
            var picture = "bg-image"; 
            var white = "white";
            //
            var divClassElement = document.getElementById("FormStyleClass"); 
            var divClass = divClassElement.className;
            //
            debugger;
 
            //
            var screenUsesColors = document.getElementById("haveColors").getAttribute("data-color"); 
            if(screenUsesColors == "yes" || divClass === picture) // adjust colors.
            {  
                
                if(divClass == outline || divClass == solid || divClass === picture)
                {   
                    // compute new margin lefts to keep screen centered
                    if(onClaimScreen) {
                         marginLeft = sb_claimMarginLeft; 
                         marginLeftForLarge = sb_claimMarginLeftLarge; 
                    }
                    else {
                         marginLeft = sb_registerMarginLeft; 
                         marginLeftForLarge =  sb_registerMarginLeftLarge;
                    }
                         
                    //
                    // sold and outline color when appropriate
                    var userColor= document.getElementById("userColor").getAttribute("data-color");
                    var headerColor= document.getElementById("headerColor").getAttribute("data-color");
                    var labelColor = document.getElementById("labelColor").getAttribute("data-color");
                    var messageColor = document.getElementById("messageColor").getAttribute("data-color");
                    // secondary button border color:  white unless type solid then label color for visabilyut.
                    // primary button same color.
                    var buttonBorders = (divClass == solid) ? labelColor: white;
                    root.style.setProperty('--user-color', userColor); 
                    root.style.setProperty('--h-color', headerColor);
                    root.style.setProperty('--label-color', labelColor);  
                    root.style.setProperty('--message-color', messageColor); 
                    root.style.setProperty('--margin-left', marginLeft);
                    // alert(marginLeftForLarge);
                    root.style.setProperty('--margin-left-for-large', marginLeftForLarge);
                    root.style.setProperty('--bb-color', buttonBorders);
                }  
            }
        }

        if(onClaimScreen) {

            // alert("onclaim1");
            medselected = document.getElementById("medselected");
            denselected = document.getElementById("denselected");
            visselected = document.getElementById("visselected");
            drgselected = document.getElementById("drgselected");

            medselected.addEventListener('change', function(event) {
 
                // when form submitted hiddenService will contain the selected service.
                var selectedService = event.target.value;
                // alert(selectedService);
                var hiddenService = document.getElementById("hiddenService");
                hiddenService.value = selectedService; 
            });

            denselected.addEventListener('change', function(event) {
 
                // when form submitted hiddenService will contain the selected service.
                var selectedService = event.target.value;
                //alert(selectedService);
                var hiddenService = document.getElementById("hiddenService");
                hiddenService.value = selectedService; 
            });

            visselected.addEventListener('change', function(event) {
 
                // when form submitted hiddenService will contain the selected service.
                var selectedService = event.target.value;
                //alert(selectedService);
                var hiddenService = document.getElementById("hiddenService");
                hiddenService.value = selectedService; 
            });

            drgselected.addEventListener('change', function(event) {
 
                // when form submitted hiddenService will contain the selected service.
                var selectedService = event.target.value;
                //alert(selectedService);
                var hiddenService = document.getElementById("hiddenService");
                hiddenService.value = selectedService; 
            }); 
        } 

        

        if(onPlanScreen)
        {
            // listener for adjustment button click
            document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;
                if(elementId != "planButton") return; 
                   
                var custId = event.target.value;
                // if this works we can remove the data-action above for browser compat.
                // alert("  plan name:  " + planName );
                // store claim id in the hidden field
                var hiddenElement = document.getElementById("selectedPlan");  
                hiddenElement.value = custId;  
                // submit the form
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  

         }); 
        } 

           if(onSelectUserCustScreen)
        {
            // listener for adjustment button click
            document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;
                if(elementId != "userCustListSelectButton") return; 
                   
                var custId = event.target.value;
                var firstName = event.target.dataset.firstname;
                var lastName = event.target.dataset.lastname;
                
                var hiddenElement = document.getElementById("selectedUserCustId");  
                hiddenElement.value = custId;   
                
                var hiddenElement2 = document.getElementById("selectedUserCustName");  
                hiddenElement2.value = firstName + " " + lastName;
                 var darkColor = e.dataset.firstname;
                // submit the form
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  

         }); 
        } 


        if(onCustomerList) // customer list process button clicks
        {

             // listener for adjustment button click
             document.addEventListener('click', function(event) {

                try {

                var elementId = event.target.id;  

                // summary, detail, none, stamps, pin 

                 if (elementId === "summary"   ||
                     elementId === "detail"    ||
                     elementId === "none"      ||
                     elementId === "stamps" ) 
                 { 
                    var buttonAction = document.getElementById("buttonAction"); 
                    buttonAction.value = event.target.value;
                    // submit the form
                    var s = document.getElementsByTagName("form");  
                    s[0].submit(); 
                 }
 
                 if(elementId ==="pin")
                 {   
                    
                    // put it into extended customers model object 
                    var pinCustId = event.target.value; 
                    var hiddenElement = document.getElementById("pinCustId");  
                    hiddenElement.value = pinCustId;  
                    // put it into extended customes model object
                    var buttonAction = document.getElementById("buttonAction"); 
                    buttonAction.value = "pin";
                    //alert(`pin - button action = ${buttonAction.value} pin id = ${pinCustId}`); 
                    // submit the form
                    var s = document.getElementsByTagName("form");  
                    s[0].submit(); 
                 }  
              
               

                } catch (error) {

                    alert("claim page js error found it is:");
                    alert(error);
                }


             });
            
            
        }

        if(onHistoryScreen) // Adjust Claim  
        {  
             // listener for adjustment button click
             document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;   
                if(elementId != "adjust") return false; 
             
                var action = event.target.value.substring(0,6);
                if(action != "Adjust") return; 
 
                // when form submitted hiddenService will contain the selected service.
                var claimIdToAdjust = event.target.value.substring(6);
                // if this works we can remove the data-action above for browser compat.
                // alert(" adjusting " + claimIdToAdjust);
                // store claim id in the hidden field
                var hiddenElement = document.getElementById("adjustedClaimId");  
                hiddenElement.value = claimIdToAdjust; 
                // set action on the submit button - route to controller logic
                var buttonAction = document.getElementById("buttonAction");
                buttonAction.value = "Adjusting";
                // submit the form
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  

         });

        }

        if(onPaymentList) // Payment List Screen
        {

            document.addEventListener('click', function(event) {

                // check for return button 
                var elementId = event.target.id;   
                if(elementId != "return") return false;  
                var action = event.target.value;  
                 // set action on the submit button - route to controller logic
                 var buttonAction = document.getElementById("buttonAction");
                 buttonAction.value = action;
                 // submit the form
                 var s = document.getElementsByTagName("form");  
                 s[0].submit();   

             }); 
        }

        

        if(onHistoryScreen) // Copy Claim  
        {  
             // listener for adjustment button click
             document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;   
                if(elementId != "copy") return false; 
             
                var action = event.target.value.substring(0,4);
                if(action != "Copy") return; 
 
                // when form submitted hiddenService will contain the selected service.
                var claimIdToCopy = event.target.value.substring(4);
                // if this works we can remove the data-action above for browser compat.
                // alert(" adjusting " + claimIdToAdjust);
                // store claim id in the hidden field
                var hiddenElement = document.getElementById("copyClaimId");  
                hiddenElement.value = claimIdToCopy; 
                // set action on the submit button - route to controller logic
                var buttonAction = document.getElementById("buttonAction");
                buttonAction.value = "Copy";
                // submit the form
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  

         });

        }


        if(onHistoryScreen) // Pay claim
        {
            // listener for adjustment button click
            document.addEventListener('click', function(event) {
 
                debugger;

                // check for adjustment submit button
                var elementId = event.target.id;
                if(elementId != "pay") return false; 

                 
                var action = event.target.value.substring(0,3);
                if(action != "Pay") return; 
  
                var buttonField = event.target.value.substring(3);

                // get the claim balance
                //alert(buttonField);
                var balanceIndex = buttonField.indexOf("Bal");
                var claimIdToPay = buttonField.substring(0,balanceIndex);
                var BalanceOwed = buttonField.substring(balanceIndex + 3); 
                //alert(BalanceOwed);
                //alert(claimIdToPay);

                // if this works we can remove the data-action above for browser compat.
                //alert(" paying " + claimIdToPay);
                // store claim id in the hidden field

                var CANCELLED_RESPONSE = null;
                var PAY_RESET = "PayReset";
                //* popup for payment amount
                var input = prompt("Enter Payment Amount",""); 
                debugger; 

                var buttonAction = document.getElementById("buttonAction"); 
                var payClaimId = document.getElementById("payClaimId"); 
                var s = document.getElementsByTagName("form");  

                // was it cancelled
                if (input === CANCELLED_RESPONSE) {
                    // user cancelled action.
                    alert("payment action cancelled.")  
                    // reload form data and focus at active claim
                    // alert("debug cancel"); 
                    buttonAction.value = PAY_RESET  
                     // hidden claim id
                    payClaimId.value = claimIdToPay;  
                    s[0].submit();  
                    return;
                }
                //alert("2");
                // now edit it; if not cancelled...
                var amt = Number.parseFloat(input);
                if(isNaN(amt) && input !== CANCELLED_RESPONSE)
                {
                    alert("Sorry, you must enter a valid amount.")  
                     // reload form data and focus at active claim 
                     buttonAction.value = PAY_RESET 
                     // hidden claim id
                     payClaimId.value = claimIdToPay;
                     // set action on the submit button - route to controller logic  
                     s[0].submit(); 
                     return;
                     
                }
                //alert("3");
                // balance must be numeric to edit 
                var bal = Number.parseFloat(BalanceOwed);
                if (isNaN(bal)) 
                {
                    alert("Can not process payment. bal is: " + bal);  
                    // reload form data and focus at active claim 
                    buttonAction.value = PAY_RESET 
                    // hidden claim id
                    payClaimId.value = claimIdToPay;
                    // set action on the submit button - route to controller logic   
                    s[0].submit(); 
                    return;
                }
                //alert("4");
                var validAmount = (amt > 0 && amt <= bal) ? true : false;
                //alert("4a");
                //alert(validAmount);
                if (validAmount == false) 
                {
                    alert("Payment amount must be greater than zero and not exceed balance owed.")  
                    // reload form data and focus at active claim 
                    buttonAction.value = PAY_RESET 
                    // hidden claim id
                    payClaimId.value = claimIdToPay;
                    // set action on the submit button - route to controller logic  
                    s[0].submit(); 
                    return;
                } 

                //alert("paying"); 
                // hidden claim id 
                payClaimId.value = claimIdToPay;
                // hidden amount 
                //alert("a");
                let paymentAmount = document.getElementById("paymentAmount");
                // put payment amount in the form 
                //alert("b " + input);
                paymentAmount.value = input;
                //
                let balanceOwedField = document.getElementById("balanceOwed");
                balanceOwedField.value = BalanceOwed;
                //alert("9");
                // set action on the submit button - route to controller logic 
                buttonAction.value = "Paying";
                // submit the form
                //alert("10");
                // alert("amt " + paymentAmount.value + " btn action " + buttonAction.value);
                // alert("balance owed " + balanceOwedField.value);
                var s = document.getElementsByTagName("form"); 
                //alert("11");
                s[0].submit();   
                
        });


    }

    if(onHistoryScreen) // Payments
    {

         // listener for payments button click
         document.addEventListener('click', function(event) {
        
                debugger;   
                
                // check for adjustment submit button
                var elementId = event.target.id;
                if(elementId != "payments") return false;  
                var action = event.target.value.substring(0,8);
                if(action != "Payments") return;  
                var ClaimIdNumber = event.target.value.substring(8);  
                var paymentsElement = document.getElementById("paymentsClaimId"); 
                paymentsElement.value = ClaimIdNumber; 
                buttonAction.value = "Payments";

                var s = document.getElementsByTagName("form"); 
                //alert("11");
                s[0].submit();   
                
         });
    }

    /* replaced with inline java script on the history html page. */
    /* 2.12.24 - comment out use java script  
     || elementId == 'FocusButton'
       did not want to scroll to top  */

    if(onHistoryScreen) // Stay and Focus button  
    {  
         // listener for stay button click
         document.addEventListener('click', function(event) { 

        debugger;   
        var elementId = event.target.id.toString(); 
        var stayOrFocus = elementId == 'StayButton' || elementId == 'FocusButton';
        if(stayOrFocus == false) { 
            return;
        } 
        

        /* Stay button processing */
        
     if (elementId == "StayButton") { 

        var buttonValue = event.target.value; 
        var newStayValue = buttonValue.indexOf("On") > -1 ? "Stay Off" : "Stay On";  
        var newToggleValue = buttonValue.indexOf("On") > -1 ? "Off" : "On"; 

      
        var newStayButton = 
        '<button '  +   
           ' class="g4stay btn btn-primary-outline st1a" '  +
           ' id="StayButton" ' +
           ' onclick="toggleStay()" ' + 
           ' value="' + newToggleValue +  '" >' +
             newStayValue
        '</button>"';
        /* -------------------------------------------------------- */  
 
        $('.g4stay').replaceWith(newStayButton);

        /* ------------------------------------------------------------ */
        /* prevent default browser action by returning false so
        /* event is handled completely by java script 
        /* ------------------------------------------------------------ */ 
       
        updateSettings("stay", newToggleValue); 
        
        return false; /* <=== prevent browser from doing anything. */

        }  

        if (elementId == "FocusButton") { 

            var buttonValue = event.target.value; 
            var newFocusValue = buttonValue.indexOf("On") > -1 ? "Focus Off" : "Focus On";  
            var newToggleValue = buttonValue.indexOf("On") > -1 ? "Off" : "On"; 
          
            var newFocusButton = 
            '<button '  +   
               ' class="g4focus btn btn-primary-outline st1a" '  +
               ' id="FocusButton" ' +
               ' onclick="toggleFocus()" ' + 
               ' value="' + newToggleValue +  '" >' +
                 newFocusValue
            '</button>"';
            /* -------------------------------------------------------- */  
     
            $('.g4focus').replaceWith(newFocusButton);
    
            /* ------------------------------------------------------------ */
            /* prevent default browser action by returning false so
            /* event is handled completely by java script 
            /* ------------------------------------------------------------ */ 
           
            updateSettings("focus", newToggleValue);  
            
            return false; /* <=== prevent browser from doing anything. */
    
            }  
                 
             

         });
    }  


    
    if(onHistoryScreen)
    {
        // history screen uses the FromPay tag and the focus tag 
         
        console.log("history screen loading java script ");
        
        var fromPay = document.getElementById("FromPay");
        console.log(fromPay);
        if(fromPay !== undefined && fromPay !== null)
        {
            // if there,  go to that tag.
            console.log("scrolling to frompay tag");
            fromPay?.scrollIntoView({  behavior: "instant"  });
            return;

        }

        // if not, check for the focus tag:

        console.log("checking focus tag");
        var v = document.getElementById("focus"); 
        if(v === undefined || v === null || v === "")
        {
            return false;
        } 
        console.log("focus tag found.");
        var claimId = $("#focus").attr("Value");
        console.log("discovered claim id is: " + claimId);
        if(claimId === "")
        {
            return false;
        } 
        console.log("scrolling ...");
        debugger; 

        v?.scrollIntoView({  behavior: "instant"  });
 
         
    }


        if(onAdmAction)
        {
            // listener for adjustment button click
            document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;
                if(elementId != "action") return; 
                   
                var actionName = event.target.value; 
                // alert("  action Name :  " + actionName );

                // store action in hidden field.
                var hiddenElement = document.getElementById("buttonAction");  
                hiddenElement.value = actionName;  
                // submit the form
                var s = document.getElementsByTagName("form"); 
                s[0].submit();   
            });
            
          } 
            
        if(onClaimScreen) {
 
            // light switch sets colors on type fields 
            // blueFields(); // turn fields blue for claim adjustment screen.
            
            loadFunction(); // get type default/current and set buttons and type fields.

        }

        if(onPlanListScreen) // get edit or remove button value
        {  
             // listener for adjustment button click
             document.addEventListener('click', function(event) { 
                // check for adjustment submit button
                var elementId = event.target.id;   
                if(elementId != "action") return false;  
                var action = event.target.value.substring(0,4); // edit or remove
                if(action != "edit" && action != "delx") return;  
                var plan = event.target.value.substring(4).trim();
                // set action on the submit button - route to controller logic
                var buttonAction = document.getElementById("buttonAction");  
                buttonAction.value = action;
                var planName = document.getElementById("planName");
                planName.value = plan;
                // submit the form 
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  

         });

        }

        
        if(onServiceListScreen) // get edit or remove button value
        {  
             // listener for adjustment button click
             document.addEventListener('click', function(event) {

                // check for adjustment submit button
                var elementId = event.target.id;   
                if(elementId != "action") return false;  
                var action = event.target.value.substring(0,4); // edit or remove
                if(action != "edit" && action != "delx") return;  
                var service = event.target.value.substring(4).trim(); 
                // set action on the submit button - route to controller logic
                var buttonAction = document.getElementById("buttonAction");  
                buttonAction.value = action; 
                var serviceName = document.getElementById("serviceName");
                serviceName.value = service;
                // submit the form 
                var s = document.getElementsByTagName("form"); 
                s[0].submit();  


         });

        }


    };
 

    function loadFunction() {


        var hiddenType = "";

        try { 

            // first time: hidden type : empty - default to 'm' = medical.
            // second for edit error: set to hidden type  

             hiddenType = document.getElementById('hiddenType').value;  

            //alert("loading hidden type " + hiddenType);

            if (hiddenType == null || hiddenType == '?' || hiddenType == '') {

                useType = "m"; 
                hiddenType.value = "m";

            } else {

                useType = hiddenType;
            }
 
            dt(useType);

    }
    catch(error)
    { 
            // if null not on claim screen
            if(hiddenType == null)
            {
                return;
            }
    }


    }

    function dMedical() {
        // solve quotes in quotes issue 
        dt("m");
    }

    function dDental() {
        // solve quotes in quotes issue 
        dt("d");
    }


    function dVision() {
        // solve quotes in quotes issue 
        dt("v");
    }


    function dDrug() {
        // solve quotes in quotes issue 
        dt("x");
    }

 

    function dt(newTypeValue) {

        // call with start to set initial button configuration on screen. 
        // the old type is in a hidden field so we can remove the old button
        // the new type is passed from the clicked button so we can add the new button 
        // note: collapse did not work for non-tr elements and button can not be put 
        // in tr. 
        // how this works: remove the old-selected-type and add old-delected-type
        // remove new-deselected and add new selected  
        // initially add 1 med selected and 3 deselected other types.

        var hiddenType = document.getElementById('hiddenType');   
     
        try { 
             

            if (newTypeValue === "m" || newTypeValue === "d"
             || newTypeValue === "v" || newTypeValue === "x") {
                 
            } else {
                alert("ClaimFields script: invalid type to script: " + value);
                return;
            } 

           
            
             var medicalButtonSelected = '<button id="medButton" type="button" class="lf btn st1  btn-danger">Medical</button>';  
             var medicalButtonDeselected = '<button onclick="dMedical()" id="medButton2" type="button" class="lg btn st1 btn-outline-danger">Medical</button>'; 
              
             var dentalButtonSelected = '<button id="denButton" type="button" class="lg btn st1 btn-primary">Dental</button>';
             var dentalButtonDeselected = '<button onclick="dDental()" id="denButton2" type="button" class="lg btn st1 btn-outline-primary">Dental</button>';


            var visionButtonSelected = '<button id="visButton" type="button" class="lg btn st1  btn-warning">Vision</button>';
            var visionButtonDeselected = '<button onclick="dVision()" id="visButton2" type="button" class="lg btn st1  btn-outline-warning">Vision</button>';
             

            var drugButtonSelected = '<button id="drgButton" type="button" class="lg btn st1 btn-success">Drug</button>';
            var drugButtonDeselected = '<button onclick="dDrug()" id="drgButton2" type="button" class="lg btn st1  btn-outline-success">Drug</button>';

            var somethingWentWrong = "<p>Something went wrong bad type. </p>"; 

            switch (newTypeValue) {

                case 'm': 

                    $("#typebuttons").empty();
                    $("#typebuttons").append(medicalButtonSelected); 
                    $("#typebuttons").append(dentalButtonDeselected);  
                    $("#typebuttons").append(visionButtonDeselected); 
                    $("#typebuttons").append(drugButtonDeselected); 
                    break;

                case 'd': 

                    $("#typebuttons").empty();
                    $("#typebuttons").append(medicalButtonDeselected);
                    $("#typebuttons").append(dentalButtonSelected);  
                    $("#typebuttons").append(visionButtonDeselected);
                    $("#typebuttons").append(drugButtonDeselected);  
                    break;

                case 'v':

                    $("#typebuttons").empty(); 
                    $("#typebuttons").append(medicalButtonDeselected); 
                    $("#typebuttons").append(dentalButtonDeselected);  
                    $("#typebuttons").append(visionButtonSelected);  
                    $("#typebuttons").append(drugButtonDeselected); 
                    break;

                case 'x':

                    $("#typebuttons").empty(); 
                    $("#typebuttons").append(medicalButtonDeselected); 
                    $("#typebuttons").append(dentalButtonDeselected);  
                    $("#typebuttons").append(visionButtonDeselected);  
                    $("#typebuttons").append(drugButtonSelected); 
                    break; 

                default:

                    $("#typebuttons").empty(); 
                    $("#typebuttons").append(somethingWentWrong);
                    break; 

            }  

            debugger;
             
       

            // different drop downs show by claim type.
           //  SwitchServiceDropDowns(newTypeValue); 

        
            // LOAD CLAIM TYPE INTO HIDDEN FIELD   
            hiddenType.value = newTypeValue;

            // update claim service with default value in the
            // service drop down box. 
            loadFirstServiceValueWhenTypeChanges(newTypeValue); 

            // different claim fields show by claim type.
            SwitchTypefields(newTypeValue);
 

        } catch (err) {

              alert("Claim Fields script error: " + err); 
        }

        function loadFirstServiceValueWhenTypeChanges(type)
        {
            // when user changes claim type put first drop down box value 
            // in the hidden field.  

            medselected = document.getElementById("medselected");
            denselected = document.getElementById("denselected");
            visselected = document.getElementById("visselected");
            drgselected = document.getElementById("drgselected");
            var service = ""; 

            switch(type)
            {
                case 'm' : service = medselected.value; break;
                case 'd' : service = denselected.value; break;
                case 'v' : service = visselected.value; break;
                case 'x' : service = drgselected.value; break;
                default: break;
            }  
            var hiddenService = document.getElementById("hiddenService");
            hiddenService.value = service; 
        }

        function SwitchTypefields(value) { 
           
            var showMed = (value === "m");
            var showDen = (value === "d");
            var showVis = (value === "v");
            var showDrg = (value === "x");

            // show fields for claim tyhpe
            var medtypefields = document.getElementById("am");
            var dentypefields = document.getElementById("dm");
            var vistypefields = document.getElementById("vm");
            var drgtypefields = document.getElementById("xm");

            medtypefields.style.display = showMed ? 'inline' : 'none';
            dentypefields.style.display = showDen ? 'inline' : 'none';
            vistypefields.style.display = showVis ? 'inline' : 'none';
            drgtypefields.style.display = showDrg ? 'inline' : 'none'; 

            // show service lists for type with label included in the div.
            medlistbox = document.getElementById("mdiv");
            denlistbox = document.getElementById("ddiv");
            vislistbox = document.getElementById("vdiv");
            drglistbox = document.getElementById("xdiv");
 
            medlistbox.style.display = showMed ? 'inline' : 'none';
            denlistbox.style.display = showDen ? 'inline' : 'none';
            vislistbox.style.display = showVis ? 'inline' : 'none';
            drglistbox.style.display = showDrg ? 'inline' : 'none';
            
            // lightswitch changes the type field colors 
            //blueFields(value);
 
            solidLabels(value);
        } 
          
    }  

    
       
    function storeService(service) {

        // storeService()
           
        // user clicks on service list box - 
        // store selection

        //alert("store service: " + service);

        var hiddenElement = document.getElementById("hiddenService");   
        hiddenElement.value = service;

        // controller will read field.
        var s = document.getElementsByTagName("form"); 
        s[0].submit();  
    };
 
 
    function blueFields(value)
    {

        // light switch bean sets the color 
        // do not use this routine

        // are we on claim screen
        var onClaimScreen = document.getElementById("typefields");
        if(onClaimScreen == null) // not on claim screen
        {
            return;
        } 

        //* blue adjustment claim fields.
        document.documentElement.style
                .setProperty('--adj-color', 'blue');

        // 
        debugger;
        var adjColor = "blue";
        var confine = document.getElementById("c2");
        var release = document.getElementById("r2");
        var tooth = document.getElementById("t2");
        var eyeware = document.getElementById("e2");
        var drug = document.getElementById("a2");
        switch(value)
        {
            case "m": confine.style.color = adjColor; 
                      release.style.color = adjColor;
                      break;
            case "d": tooth.style.color = adjColor;
                      break;
            case "v": eyeware.style.color = adjColor;
                      break;
            case "x": drug.style.color = adjColor;
                      break;
            default: break;
        }  
    }

    function solidLabels(value) {

        // when solid style is selected for the claim screen
        // the type and drop down service box should be 
        // colored to match the other labels using 'labelColor'
        // for easy readability.

         // are we on claim screen
         var onClaimScreen = document.getElementById("typefields");
         if(onClaimScreen == null) // not on claim screen
         {
             return;
         } 

         var screenUsesColors = document.getElementById("haveColors").getAttribute("data-color"); 
         if(screenUsesColors == "yes") // solid or outline styles applied.
         {  
             let root = document.documentElement; 
             var outline = "bg-outline";
             var solid = "bg-solid"; 
             var divClassElement = document.getElementById("FormStyleClass"); 
             var divClass = divClassElement.className;
             if(divClass != solid)
             { 
                 return;
             }

             // keep going... solid style used , next set  type / service labels to match labelColor.
         }
         else
         {
             // exit we are only interested in solid styles
             return;
         }

         debugger;
         // type labels c1, r1, t1, e1, a1;
         var confine = document.getElementById("c1");
         var release = document.getElementById("r1");
         var tooth = document.getElementById("t1");
         var eyeware = document.getElementById("e1");
         var drug = document.getElementById("a1");
         // service label  
         // mlab, dlab, vlab, xlab;
         var mlab = document.getElementById("mlab");
         var dlab = document.getElementById("dlab");
         var vlab = document.getElementById("vlab");
         var xlab = document.getElementById("xlab");
         //
         switch(value)
         {
             case "m": confine.style.color = labelColor; 
                       release.style.color = labelColor;
                       mlab.style.color = labelColor;
                       break;
             case "d": tooth.style.color = labelColor;
                       dlab.style.color = labelColor;
                       break;
             case "v": eyeware.style.color = labelColor;
                       vlab.style.color = labelColor;
                       break;
             case "x": drug.style.color = labelColor;
                       xlab.style.color = labelColor;
                       break;
             default: break;
         }  
    }
  
   
  