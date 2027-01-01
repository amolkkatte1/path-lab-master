
package pathlabmaster.pojo;

import java.math.BigDecimal;
import jakarta.persistence.Column;

public class ParameterRange {

    @Column(precision = 10, scale = 2)
    private BigDecimal lower;

    @Column(precision = 10, scale = 2)
    private BigDecimal upper;

    private String range;

    public BigDecimal getLower() {
        return lower;
    }

    public void setLower(BigDecimal lower) {
        this.lower = lower;
    }

    public BigDecimal getUpper() {
        return upper;
    }

    public void setUpper(BigDecimal upper) {
        this.upper = upper;
    }

    public String getRange() {
        return range;
    }

    public void setRange(String range) {
        this.range = range;
    }

	@Override
	public String toString() {
		return "ParameterRange [lower=" + lower + ", upper=" + upper + ", range=" + range + "]";
	}
}
