package pathlabmaster.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pathlabmaster.pojo.ParameterMaster;
import pathlabmaster.pojo.ParameterRangeMaster;

public interface ParameterRangeMasterRepository extends JpaRepository<ParameterRangeMaster, Long> {
	  Optional<ParameterRangeMaster> findByTestIdAndLabId(
	            Long testId, Long labId);

	  List<ParameterRangeMaster> findByTestIdIn(List<Long> testIds);
}