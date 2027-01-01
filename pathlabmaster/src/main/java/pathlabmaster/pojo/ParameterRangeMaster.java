package pathlabmaster.pojo;

import java.math.BigDecimal;
import java.util.Map;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "parameter_range_master")
public class ParameterRangeMaster {

	@Id
	private Long parameterRangeId;

	private Long testId;

	private Long labId;
	@JdbcTypeCode(SqlTypes.JSON)
	private  Map<String,Map<Long, ParameterRange>> reffrenceRange;

	private Long createdBy;

	private Long updatedBy;

	private String createdAt;

	private String updatedAt;

	public ParameterRangeMaster() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Long getParameterRangeId() {
		return parameterRangeId;
	}

	public void setParameterRangeId(Long parameterRangeId) {
		this.parameterRangeId = parameterRangeId;
	}

	public Long getTestId() {
		return testId;
	}

	public void setTestId(Long testId) {
		this.testId = testId;
	}

	public Long getLabId() {
		return labId;
	}

	public void setLabId(Long labId) {
		this.labId = labId;
	}

	public Map<String, Map<Long, ParameterRange>> getReffrenceRange() {
		return reffrenceRange;
	}

	public void setReffrenceRange(Map<String, Map<Long, ParameterRange>> reffrenceRange) {
		this.reffrenceRange = reffrenceRange;
	}

	public Long getCreatedBy() {
		return createdBy;
	}

	public void setCreatedBy(Long createdBy) {
		this.createdBy = createdBy;
	}

	public Long getUpdatedBy() {
		return updatedBy;
	}

	public void setUpdatedBy(Long updatedBy) {
		this.updatedBy = updatedBy;
	}

	public String getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(String createdAt) {
		this.createdAt = createdAt;
	}

	public String getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(String updatedAt) {
		this.updatedAt = updatedAt;
	}

	@Override
	public String toString() {
		return "ParameterRangeMaster [parameterRangeid=" + parameterRangeId + ", testId=" + testId + ", labId=" + labId
				+ ", reffrenceRange=" + reffrenceRange + ", createdBy=" + createdBy + ", updatedBy=" + updatedBy
				+ ", createdAt=" + createdAt + ", updatedAt=" + updatedAt + "]";
	}

}
