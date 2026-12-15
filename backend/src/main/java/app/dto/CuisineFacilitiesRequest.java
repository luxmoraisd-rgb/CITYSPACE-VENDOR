
package app.dto;

import java.util.List;

import lombok.Data;

@Data
public class CuisineFacilitiesRequest {

    private List<String> cuisine;

    private List<String> facilities;
}
