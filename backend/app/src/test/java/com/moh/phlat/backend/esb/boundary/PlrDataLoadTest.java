package com.moh.phlat.backend.esb.boundary;

import com.moh.phlat.backend.esb.json.MaintainFacilityResponse;
import com.moh.phlat.backend.esb.json.MaintainHdsResponse;
import com.moh.phlat.backend.esb.json.OFRelationshipResponse;
import com.moh.phlat.backend.esb.json.PlrLoadResults;
import com.moh.phlat.backend.esb.json.PlrResponse;
import com.moh.phlat.backend.model.Control;
import com.moh.phlat.backend.model.ProcessData;
import org.apache.commons.lang3.reflect.FieldUtils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/**
 * @author CGI
 */
@ExtendWith(MockitoExtension.class)
class PlrDataLoadTest {

    @Spy
    @InjectMocks
    PlrDataLoad underTest;

    @Mock
    PlrEsbBoundary mockEsbBoundary;

    @BeforeEach
    void setUp() throws IllegalAccessException {
        FieldUtils.writeField(underTest, "plrEsbBoundary", mockEsbBoundary, true);
    }

    @AfterEach
    void tearDown() {
    }

    @Test
    public void testCreateFacility() throws Exception {
        Control control = createControlData();
        control.setLoadTypeFacility(true);
        ProcessData processData = createProcessData();

        doNothing().when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());

        MaintainFacilityResponse facilityResponse = (MaintainFacilityResponse) callPrivateMethod2Params(processData,
                "createFacility", control);
        assertNotNull(facilityResponse);
    }

    @Test
    public void testCreateHds() throws Exception {
        Control control = createControlData();
        control.setLoadTypeHds(true);
        ProcessData processData = createProcessData();
        processData.setPlrFacilityId("999999");
        processData.setFacIfcId("IFC.XXXXXXXX.BC.PRS");

        doNothing().when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());

        MaintainHdsResponse hdsResponse = (MaintainHdsResponse) callPrivateMethod2Params(processData,
                "createHdsProvider", control);
        assertNotNull(hdsResponse);
    }

    @Test
    public void testCreateOFRelationship() throws Exception {
        Control control = createControlData();
        control.setLoadTypeOFRelationship(true);
        ProcessData processData = createProcessData();
        processData.setPlrFacilityId("999999");
        processData.setFacIfcId("IFC.XXXXXXXX.BC.PRS");
        processData.setHdsPauthId("999999");
        processData.setHdsIpcId("IPC.XXXXXXXX.BC.PRS");
        processData.setHdsCpnId("CPN.XXXXXXXX.BC.PRS");

        doNothing().when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());

        OFRelationshipResponse oFResponse = (OFRelationshipResponse) callPrivateMethod2Params(processData,
                "createOFRelationship", control);
        assertNotNull(oFResponse);
    }

    private Control createControlData() {
        Control control = new Control();
        control.setId(5L);
        control.setFileName("Test Facility");
        control.setUserId("XXX@idir");
        control.setBatchLabelName("Test Facility");
        control.setLoadTypeFacility(false);
        control.setLoadTypeHds(false);
        control.setLoadTypeOrg(false);
        control.setLoadTypeOFRelationship(false);
        control.setLoadTypeOORelationship(false);
        control.setLoadTypeIORelationship(false);
        control.setStatusCode("PLR_LOAD_IN_PROGRESS");
        control.setCreatedBy("XXX@idir");
        control.setUpdatedBy("XXX@idir");
        return control;
    }

    private ProcessData createProcessData() {
        ProcessData processData = new ProcessData();
        processData.setId(1664L);
        processData.setControlTableId(5L);
        processData.setStakeholder("CP");
        processData.setHdsCategoryCode("ORGANIZATION");
        processData.setHdsType("PHARMACY");
        processData.setHdsName("Northern Haida Gwaii Hospital and Health Centre");
        processData.setHdsProviderIdentifier1("12345");
        processData.setHdsProviderIdentifierType1("PHYID");
        processData.setHdsBusTelAreaCode("999");
        processData.setHdsBusTelNumber("9999");
        processData.setHdsTelExtension("999");
        processData.setHdsCellAreaCode("999");
        processData.setHdsCellNumber("9999");
        processData.setHdsFaxAreaCode("999");
        processData.setHdsFaxNumber("9999");
        processData.setHdsEmail("XXX@email.com");
        processData.setHdsWebsite("WEBSITE");
        processData.setFacRelnType("LOCATION OF");
        processData.setFacTypeCode("BUILDING");
        processData.setFacCivicAddr("12680 HARRISON AVE, RICHMOND, BC, V6V 2R7");
        processData.setPhysicalAddr1("12680 HARRISON AVE");
        processData.setPhysicalCity("RICHMOND");
        processData.setPhysicalProvince("BC");
        processData.setPhysicalPcode("V6V 2R7");
        processData.setPhysicalCountry("CANADA");
        processData.setMailAddr1("12680 HARRISON AVE");
        processData.setMailAddr2("PO BOX 319");
        processData.setMailCity("RICHMOND");
        processData.setMailPcode("V6V 2R7");
        processData.setMailCountry("CANADA");
        processData.setRowstatusCode("VALID");
        processData.setCreatedBy("XXX@idir");
        processData.setUpdatedBy("XXX@idir");

        return processData;
    }

    @Test
    public void testHDSAdd_PhysicalAddressNew() throws Exception {
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("ADD");
        processData.setPhysicalAddressGroupAction(null);
        processData.setHdsIpcId(null);
        processData.setHdsCpnId(null);

        assertTrue((boolean) callPrivateMethod(processData, "isPhysicalAddressNewOrChg"));
    }

    @Test
    public void testHDSUpdate_NoAddressParametersChange() throws Exception {
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB
        setPLRPhysicalAddressFromDB(processData);

        assertFalse((boolean) callPrivateMethod(processData, "isPhysicalAddressNewOrChg"));
    }

    @Test
    public void testHDSUpdate_AddressLinesChange() throws Exception {
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB
        setPLRPhysicalAddressFromDB(processData);

        processData.setPhysicalAddr1("1300 HARRISON AVE");
        processData.setFacCivicAddr("1300 HARRISON AVE, RICHMOND, BC");


        assertTrue((boolean) callPrivateMethod(processData, "isPhysicalAddressNewOrChg"));
    }

    @Test
    public void testHDSUpdate_CityChange() throws Exception {
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB
        setPLRPhysicalAddressFromDB(processData);

        processData.setPhysicalCity("Victoria");

        assertTrue((boolean) callPrivateMethod(processData, "isPhysicalAddressNewOrChg"));
    }

    @Test
    public void testHDSUpdate_Add2Change_DBaddr2Null() throws Exception {
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB
        setPLRPhysicalAddressFromDB(processData);
        processData.setPlrPhysicalAddr2(null);

        assertTrue((boolean) callPrivateMethod(processData, "isPhysicalAddressNewOrChg"));
    }

    @Test
    public void testUpdateLoadPlr_FacilityIdInCSV_NoPhysicalAddressChg_NoO2F() {
        Control control = createControlDataForLoadWithChangedAddress();
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction(null);
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB for Update
        setPLRPhysicalAddressFromDB(processData);
        //Set Facility ID
        processData.setFacIfcId("IFC.1234.BC.PRS");

        doNothing().when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());
        PlrLoadResults results = underTest.loadPlrViaEsb(control, processData);

        assertNotNull(results.getFacilityResult());
        // One time for Update HDS - No facility, No O2F
        verify(mockEsbBoundary, times(1)).maintainProvider(Mockito.eq(control), Mockito.any(),
                Mockito.any());
    }

    @Test
    public void testUpdateLoadPlr_NoFacilityIdInCSV_NoPhysicalAddressChg_NoO2F() {
        Control control = createControlDataForLoadWithChangedAddress();
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction(null);
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB for Update
        setPLRPhysicalAddressFromDB(processData);
        //Set Facility ID
        processData.setFacIfcId(null);

        // Modify MaintainFacilityResponse to have IFC (Facility ID is needed for O2F) from Method Parameters which is index 2
        // as maintainProvider has have void return type and cannot return a value on mocking.
        // Alternatively, we can also mock PlrEsbBoundary.plrJsonToProcessData()
        Mockito.doAnswer(invocation -> {
            PlrResponse response = invocation.getArgument(2); // Get MaintainFacilityResponse from Method Parameters
            // Only Modify response if it is of type MaintainFacilityResponse
            // Do not modify MaintainHdsResponse or OFRelationshipResponse for maintainProvider()
            if (response instanceof MaintainFacilityResponse facilityResponse) {
                facilityResponse.plrJsonToProcessData(createFacilityResponse());
            }
            return null;
        }).when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());

        PlrLoadResults results = underTest.loadPlrViaEsb(control, processData);

        assertNotNull(results.getFacilityResult());
        assertEquals("IFC.1234.BC.PRS", processData.getFacIfcId());
        // One time for Update HDS, Create facility, No O2F
        verify(mockEsbBoundary, times(2)).maintainProvider(Mockito.eq(control), Mockito.any(),
                Mockito.any());
    }

    @Test
    public void testUpdateLoadPlr_FacilityIdInCSV_PhysicalAddressChg_CreateO2F() {
        Control control = createControlDataForLoadWithChangedAddress();
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB for Update
        setPLRPhysicalAddressFromDB(processData);
        processData.setPhysicalAddr1("1300 HARRISON AVE");
        processData.setFacCivicAddr("1300 HARRISON AVE, RICHMOND, BC");

        //Set Facility ID
        processData.setFacIfcId("IFC.1234.BC.PRS");

        doNothing().when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());
        PlrLoadResults results = underTest.loadPlrViaEsb(control, processData);

        assertNotNull(results.getFacilityResult());
        // 3 times for Update HDS, Update/Fetch FacilityID (address Change-New facility) and Create O2F (address Change)
        verify(mockEsbBoundary, times(3)).maintainProvider(Mockito.eq(control), Mockito.any(),
                Mockito.any());
    }

    @Test
    public void testUpdateLoadPlr_NoFacilityIdInCSV_PhysicalAddressChg_CreateO2F() {
        Control control = createControlDataForLoadWithChangedAddress();
        ProcessData processData = createProcessDataForPhysicalAddressChg();
        processData.setRecordAction("CHG");
        processData.setPhysicalAddressGroupAction("CHG");
        processData.setHdsIpcId("IPC.1234.BC.PRS");
        processData.setHdsCpnId("CPN.1234.BC.PRS");

        //To Sync from DB For update
        setPLRPhysicalAddressFromDB(processData);
        processData.setPhysicalAddr1("1300 HARRISON AVE");
        processData.setFacCivicAddr("1300 HARRISON AVE, RICHMOND, BC");
        //Set Facility ID
        processData.setFacIfcId(null);

        // Modify MaintainFacilityResponse to have IFC (Facility ID is needed for O2F) from Method Parameters which is index 2
        // as maintainProvider has have void return type and cannot return a value on mocking.
        // Alternatively, we can also mock PlrEsbBoundary.plrJsonToProcessData()
        Mockito.doAnswer(invocation -> {
            PlrResponse response = invocation.getArgument(2); // Get MaintainFacilityResponse from Method Parameters
            // Only Modify response if it is of type MaintainFacilityResponse
            // Do not modify MaintainHdsResponse or OFRelationshipResponse for maintainProvider()
            if (response instanceof MaintainFacilityResponse facilityResponse) {
                facilityResponse.plrJsonToProcessData(createFacilityResponse());
            }
            return null;
        }).when(mockEsbBoundary).maintainProvider(Mockito.any(), Mockito.any(), Mockito.any());

        PlrLoadResults results = underTest.loadPlrViaEsb(control, processData);

        assertNotNull(results.getFacilityResult());
        assertEquals("IFC.1234.BC.PRS", processData.getFacIfcId());
        // 3 times for Update HDS, Create FacilityID (address Change-New facility) and Create O2F (address Change)
        verify(mockEsbBoundary, times(3)).maintainProvider(Mockito.eq(control), Mockito.any(),
                Mockito.any());
    }

    private String createFacilityResponse() {
        return "{\"acknowledgments\":[],\"facility\":{\"facilityIdentifiers\":[{\"typeCode\":\"IFC\",\"facilityId\":\"1234\",\"identifier\":\"IFC.1234.BC.PRS\"}]}}";
    }

    private Object callPrivateMethod(ProcessData processData, String methodName) throws Exception {
        Method method = PlrDataLoad.class.getDeclaredMethod(methodName, ProcessData.class);
        method.setAccessible(true);
        return method.invoke(underTest, processData);
    }

    private Object callPrivateMethod2Params(ProcessData processData, String methodName, Control control) throws Exception {
        Method method = PlrDataLoad.class.getDeclaredMethod(methodName, Control.class, ProcessData.class);
        method.setAccessible(true);
        return method.invoke(underTest, control, processData);
    }

    private void setPLRPhysicalAddressFromDB(ProcessData processData) {
        processData.setPlrPhysicalAddr1("1200 HARRISON AVE");
        processData.setPlrPhysicalAddr2("Unit 1");
        processData.setPlrPhysicalAddr3("Building A");
        processData.setPlrPhysicalAddr4("Floor 2");
        processData.setPlrPhysicalCity("RICHMOND");
        processData.setPlrPhysicalProvince("British Columbia");
        processData.setPlrPhysicalCountry("CA");
        processData.setPlrFacilityId("1200 HARRISON AVE");
    }

    private Control createControlDataForLoadWithChangedAddress() {
        Control control = new Control();
        control.setId(12L);
        control.setFileName("Test Change Physical Address");
        control.setUserId("aaa@idir");
        control.setBatchLabelName("Test Change Physical Address");
        control.setLoadTypeFacility(true);
        control.setLoadTypeHds(true);
        control.setLoadTypeOFRelationship(true);

        return control;
    }

    private ProcessData createProcessDataForPhysicalAddressChg() {
        ProcessData processData = new ProcessData();
        processData.setId(111L);
        processData.setControlTableId(12L);
        processData.setStakeholder("HLBC");
        processData.setHdsCategoryCode("ORGANIZATION");

        processData.setHdsType("EMERGENCY");
        processData.setHdsName("Northern Hospital and Health Centre");

        processData.setHdsProviderIdentifier1("123456");
        processData.setHdsProviderIdentifierType1("HLBCID");

        processData.setHdsBusTelAreaCode("11");
        processData.setHdsBusTelNumber("22");
        processData.setHdsTelExtension("33");
        processData.setHdsCellAreaCode("44");
        processData.setHdsCellNumber("55");
        processData.setHdsFaxAreaCode("66");
        processData.setHdsFaxNumber("77");
        processData.setHdsEmail("abc@email.com");
        processData.setHdsWebsite("WEBSITE");

        processData.setFacRelnType("LOCATION OF");
        processData.setFacTypeCode("BUILDING");
        processData.setFacCivicAddr("1200 HARRISON AVE, RICHMOND, BC");

        processData.setPhysicalAddr1("1200 HARRISON AVE");
        processData.setPhysicalAddr2("Unit 1");
        processData.setPhysicalAddr3("Building A");
        processData.setPhysicalAddr4("Floor 2");
        processData.setPhysicalCity("RICHMOND");
        processData.setPhysicalProvince("BC");
        processData.setPhysicalCountry("CANADA");

        processData.setMailAddr1("1200 HARRISON AVE");
        processData.setMailAddr2("PO BOX 300");
        processData.setMailCity("RICHMOND");
        processData.setMailPcode("V6B 2R7");
        processData.setMailCountry("CANADA");
        processData.setRowstatusCode("VALID");

        return processData;
    }

}
