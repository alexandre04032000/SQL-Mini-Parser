CREATE TABLE DIM_LO_INFO (
    LO_ID INT PRIMARY KEY AUTO_INCREMENT,
    Property_Title VARCHAR(355),
    Address VARCHAR(255),
    Street_Address VARCHAR(255),
    City VARCHAR(30),
    State_ini VARCHAR(15),
    Zip VARCHAR(30),
    Property_Type VARCHAR(15),
    Highway VARCHAR(15),
    Train VARCHAR(15)
);

CREATE TABLE DIM_PROPERTY_INFO (
    PROPERTY_ID INT PRIMARY KEY AUTO_INCREMENT,
    HTW VARCHAR(20),
    Pool VARCHAR(20),
    Commercial VARCHAR(20),
    Water VARCHAR(20),
    Sewage VARCHAR(20),
    Parking VARCHAR(20),
    BasementYesNo VARCHAR(20),
    Layout VARCHAR(20),
    Rent_Restricted VARCHAR(20),
    Subdivision VARCHAR(20)
);

CREATE TABLE DIM_REHAB (
    REHAB_ID INT PRIMARY KEY AUTO_INCREMENT,
    Paint VARCHAR(20),
    Flooring_Flag VARCHAR(20),
    Foundation_Flag VARCHAR(20),
    Roof_Flag VARCHAR(20),
    HVAC_Flag VARCHAR(20),
    Kitchen_Flag VARCHAR(20),
    Bathroom_Flag VARCHAR(20),
    Appliances_Flag VARCHAR(20),
    Windows_Flag VARCHAR(20),
    Landscaping_Flag VARCHAR(20),
    Trashout_Flag VARCHAR(20)
);

CREATE TABLE DIM_MARKET_INFO (
    MARKET_ID INT PRIMARY KEY AUTO_INCREMENT,
    Reviewed_Status VARCHAR(20),
    Most_Recent_Status VARCHAR(20),
    Source VARCHAR(20),
    Market VARCHAR(20),
    Occupancy VARCHAR(20),
    Flood VARCHAR(20),
    Selling_Reason VARCHAR(20),
    Seller_Retained_Broker VARCHAR(20),
    Final_Reviewer VARCHAR(20)  
);

CREATE TABLE DIM_HOA (
    HOA_ID INT PRIMARY KEY AUTO_INCREMENT,
    HOA_FLAG VARCHAR(20)
);

CREATE TABLE FACTS (
    Fact_ID INT PRIMARY KEY AUTO_INCREMENT,
    List_Price INT,
    Previous_Rent INT,
    ARV INT,
    Rent_Zestimate INT,
    Low_FMR INT,
    Redfin_Value INT,
    HOA INT,
    Tax_Rate DOUBLE,
    SQFT_Basement INT,
    Year_Built INT,
    SQFT_MU INT,
    SQFT_Total INT,
    Bed INT,
    Bath INT,
    Net_Yield DOUBLE,
    IRR DOUBLE,
    Neighborhood_Rating INT,
    Latitude FLOAT,
    Longitude FLOAT,
    Taxes INT,
    School_Average DOUBLE,
    Underwriting_Rehab INT,
    Rehab_Calculation INT,
	
    LO_ID INT,
    PROPERTY_ID INT,
    REHAB_ID INT,
    MARKET_ID INT,
    HOA_ID INT,

    FOREIGN KEY (LO_ID) REFERENCES DIM_LO_INFO(LO_ID),
    FOREIGN KEY (PROPERTY_ID) REFERENCES DIM_PROPERTY_INFO(PROPERTY_ID),
    FOREIGN KEY (REHAB_ID) REFERENCES DIM_REHAB(REHAB_ID),
    FOREIGN KEY (MARKET_ID) REFERENCES DIM_MARKET_INFO(MARKET_ID),
    FOREIGN KEY (HOA_ID) REFERENCES DIM_HOA(HOA_ID)
);
