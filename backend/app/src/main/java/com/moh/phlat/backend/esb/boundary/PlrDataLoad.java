package com.moh.phlat.backend.esb.boundary;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import com.moh.phlat.backend.esb.json.MaintainFacilityRequest;
import com.moh.phlat.backend.esb.json.MaintainFacilityResponse;
import com.moh.phlat.backend.esb.json.MaintainHdsRequest;
import com.moh.phlat.backend.esb.json.MaintainHdsResponse;
import com.moh.phlat.backend.esb.json.OFRelationshipRequest;
import com.moh.phlat.backend.esb.json.OFRelationshipResponse;
import com.moh.phlat.backend.esb.json.PlrLoadResults;
import com.moh.phlat.backend.model.Control;
import com.moh.phlat.backend.model.ProcessData;
import static com.moh.phlat.backend.databc.util.Constants.ADD;
import static com.moh.phlat.backend.esb.util.PlrDataLoadUtils.formatString;

import lombok.Getter;

@Component
public class PlrDataLoad {
	
	@Autowired
	@Getter
	private PlrEsbBoundary plrEsbBoundary;

	private static final Logger logger = LoggerFactory.getLogger(PlrDataLoad.class);

	public PlrLoadResults loadPlrViaEsb(Control control, ProcessData processData) {
		
		PlrLoadResults maintainResults = new PlrLoadResults();

		// Check for address-change before loading to PLR
		boolean isPhysicalAddressChg = isPhysicalAddressNewOrChg(processData);

		if (isPhysicalAddressChg) {
			logger.info("Physical Address has changed and is a different value than PLR. {}", processData.getPhysicalAddr1());
		}

		// Facility Load
		if (control.getLoadTypeFacility()) {
			if (isPhysicalAddressChg || !StringUtils.hasText(processData.getFacIfcId())) {
				MaintainFacilityResponse facilityResponse = createFacility(control, processData);
				maintainResults.setFacilityResult(facilityResponse);
			} else {
				// If this record already has a facility ID, mark it as loaded and skip
				maintainResults.setFacilityResult(new MaintainFacilityResponse(true));
			}
		}

		// HDS Load
		if (control.getLoadTypeHds()) {
			if (StringUtils.hasText(processData.getFacIfcId())
					&& !StringUtils.hasText(processData.getHdsPauthId())
					&& !StringUtils.hasText(processData.getHdsCpnId())
					&& !StringUtils.hasText(processData.getHdsIpcId())
					&& !isHdsUpdate(processData.getRecordAction())) {
				// Create HDS
				MaintainHdsResponse hdsResponse = createHdsProvider(control, processData);
				maintainResults.setHdsResult(hdsResponse);
			} else if (isHdsUpdate(processData.getRecordAction())) {
				// Update HDS
				MaintainHdsResponse hdsResponse = updateHdsProvider(control, processData);
				maintainResults.setHdsResult(hdsResponse);
			} else {
				// HDS Identifiers are present but the Record Action is blank or ADD; mark as not loaded and skip
				maintainResults.setHdsResult(new MaintainHdsResponse(false));
			}
		}
		//OF Relationship Load
		if (control.getLoadTypeOFRelationship() && isPhysicalAddressChg
				&& StringUtils.hasText(processData.getFacIfcId())
				&& StringUtils.hasText(processData.getHdsIpcId())) {
			if (isPhysicalAddressChg) {
				OFRelationshipResponse ofResponse = createOFRelationship(control, processData);
				maintainResults.setOFResult(ofResponse);
			} else {
				// When Physical address is not changed; mark as loaded and skip
				maintainResults.setOFResult(new OFRelationshipResponse(true));
			}
		} else {
			// Facility and/or HDS are missing; mark as not loaded and skip
			maintainResults.setOFResult(new OFRelationshipResponse(false));
		}
		return maintainResults;
	}


	private MaintainFacilityResponse createFacility(Control control, ProcessData processData) {
		
		MaintainFacilityRequest maintainFacilityRequest = new MaintainFacilityRequest(processData);
		MaintainFacilityResponse maintainFacilityResponse = new MaintainFacilityResponse(processData);
		
		plrEsbBoundary.maintainProvider(control, maintainFacilityRequest, maintainFacilityResponse);
		
		return maintainFacilityResponse;
	}
	
	private MaintainHdsResponse createHdsProvider(Control control, ProcessData processData) {
		MaintainHdsRequest maintainHdsRequest = new MaintainHdsRequest(processData);
		MaintainHdsResponse maintainHdsResponse = new MaintainHdsResponse(processData);
		
		plrEsbBoundary.maintainProvider(control, maintainHdsRequest, maintainHdsResponse);
		
		return maintainHdsResponse;
	}
	
	private MaintainHdsResponse updateHdsProvider(Control control, ProcessData processData) {
		MaintainHdsRequest maintainHdsRequest = new MaintainHdsRequest(processData, true);
		MaintainHdsResponse maintainHdsResponse = new MaintainHdsResponse(processData);
		
		plrEsbBoundary.maintainProvider(control, maintainHdsRequest, maintainHdsResponse);
		
		return maintainHdsResponse;
	}
	
	private OFRelationshipResponse createOFRelationship(Control control, ProcessData processData) {
		OFRelationshipRequest oFRelationshipRequest = new OFRelationshipRequest(processData);
		OFRelationshipResponse oFRelationshipResponse = new OFRelationshipResponse(processData);
		
		plrEsbBoundary.maintainProvider(control, oFRelationshipRequest, oFRelationshipResponse);
		
		return oFRelationshipResponse;
	}

    private boolean isHdsUpdate(String recordAction) {
        return StringUtils.hasText(recordAction) && !ADD.equals(recordAction);
    }

	private boolean isHdsPhysicalAddressUpdate(String physicalAddressGroupAction) {
		return StringUtils.hasText(physicalAddressGroupAction)
				&& !physicalAddressGroupAction.equalsIgnoreCase(ADD);
	}

	/**
	 * Checks if the physical address is new or changed by comparing physical address fields.
	 * Compares Null values as empty String and trims the values before comparison.
	 *
	 * @param processData the ProcessData
	 * @return true if the physical address is new or changed, false otherwise.
	 */
	private boolean isPhysicalAddressNewOrChg(ProcessData processData) {
		// New HDS address or check if address has changed in case of update
		// Postal code, province and purpose code - to be excluded from address-change check
		return !isHdsUpdate(processData.getRecordAction()) || (isHdsUpdate(processData.getRecordAction())
				&& isHdsPhysicalAddressUpdate(processData.getPhysicalAddressGroupAction()) &&
				!(formatString(processData.getPhysicalAddr1()).equalsIgnoreCase(formatString(processData.getPlrPhysicalAddr1()))
						&& formatString(processData.getPhysicalAddr2()).equalsIgnoreCase(formatString(processData.getPlrPhysicalAddr2()))
						&& formatString(processData.getPhysicalAddr3()).equalsIgnoreCase(formatString(processData.getPlrPhysicalAddr3()))
						&& formatString(processData.getPhysicalAddr4()).equalsIgnoreCase(formatString(processData.getPlrPhysicalAddr4()))
						&& formatString(processData.getPhysicalCity()).equalsIgnoreCase(formatString(processData.getPlrPhysicalCity()))));
	}
}
