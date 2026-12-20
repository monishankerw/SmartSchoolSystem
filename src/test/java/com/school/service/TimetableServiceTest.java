package com.school.service;

import com.school.dto.TimetableForm;
import com.school.dto.TimetableGrid;
import com.school.entity.Employee;
import com.school.entity.SchoolClass;
import com.school.entity.Section;
import com.school.entity.Subject;
import com.school.entity.Teacher;
import com.school.entity.Timetable;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.repository.SectionRepository;
import com.school.repository.SubjectRepository;
import com.school.repository.TeacherRepository;
import com.school.repository.TimetableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DataIntegrityViolationException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class TimetableServiceTest {

    @Mock TimetableRepository timetableRepository;
    @Mock SectionRepository sectionRepository;
    @Mock SubjectRepository subjectRepository;
    @Mock TeacherRepository teacherRepository;
    @Mock AuditService auditService;
    @InjectMocks TimetableService service;

    private Section section;
    private Subject subject;
    private Teacher teacher;

    @BeforeEach
    void setUp() {
        SchoolClass c8 = new SchoolClass();
        c8.setId(8L);
        c8.setName("Class 8");
        section = new Section();
        section.setId(10L);
        section.setName("A");
        section.setSchoolClass(c8);
        subject = new Subject();
        subject.setId(1L);
        subject.setName("Mathematics");
        subject.setSchoolClass(c8);
        Employee e = new Employee();
        e.setFirstName("Anita");
        teacher = new Teacher();
        teacher.setId(5L);
        teacher.setEmployee(e);
        when(sectionRepository.findWithDetailsById(10L)).thenReturn(Optional.of(section));
        when(subjectRepository.findById(1L)).thenReturn(Optional.of(subject));
        when(teacherRepository.findWithEmployeeById(5L)).thenReturn(Optional.of(teacher));
        when(timetableRepository.saveAndFlush(any())).thenAnswer(inv -> inv.getArgument(0));
    }

    private TimetableForm form() {
        TimetableForm f = new TimetableForm();
        f.setSectionId(10L);
        f.setDayOfWeek(DayOfWeek.TUESDAY);
        f.setPeriodNumber(2);
        f.setStartTime(LocalTime.of(8, 40));
        f.setEndTime(LocalTime.of(9, 20));
        f.setSubjectId(1L);
        f.setTeacherId(5L);
        f.setRoomNo(" 201 ");
        return f;
    }

    @Test
    void createsEntry() {
        Timetable t = service.create(form());
        assertThat(t.getSection()).isSameAs(section);
        assertThat(t.getTeacher()).isSameAs(teacher);
        assertThat(t.getRoomNo()).isEqualTo("201");
    }

    @Test
    void rejectsEndTimeNotAfterStart() {
        TimetableForm f = form();
        f.setEndTime(LocalTime.of(8, 40));
        assertThatThrownBy(() -> service.create(f)).isInstanceOf(BusinessException.class).hasMessageContaining("end time");
    }

    @Test
    void rejectsSubjectOfAnotherClass() {
        SchoolClass c6 = new SchoolClass();
        c6.setId(6L);
        c6.setName("Class 6");
        subject.setSchoolClass(c6);
        assertThatThrownBy(() -> service.create(form())).isInstanceOf(BusinessException.class).hasMessageContaining("not taught");
        verify(timetableRepository, never()).saveAndFlush(any());
    }

    @Test
    void detectsSectionSlotClash() {
        when(timetableRepository.existsBySectionIdAndDayOfWeekAndPeriodNumber(10L, DayOfWeek.TUESDAY, 2)).thenReturn(true);
        assertThatThrownBy(() -> service.create(form())).isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("already has a class");
    }

    @Test
    void detectsTeacherSlotClash() {
        when(timetableRepository.existsByTeacherIdAndDayOfWeekAndPeriodNumber(5L, DayOfWeek.TUESDAY, 2)).thenReturn(true);
        assertThatThrownBy(() -> service.create(form())).isInstanceOf(DuplicateResourceException.class)
                .hasMessageContaining("Anita");
    }

    @Test
    void updateIgnoresOwnSlot() {
        Timetable existing = new Timetable();
        existing.setId(50L);
        when(timetableRepository.findWithDetailsById(50L)).thenReturn(Optional.of(existing));
        when(timetableRepository.existsBySectionIdAndDayOfWeekAndPeriodNumber(any(), any(), any())).thenReturn(true);
        when(timetableRepository.existsBySectionIdAndDayOfWeekAndPeriodNumberAndIdNot(10L, DayOfWeek.TUESDAY, 2, 50L)).thenReturn(false);
        Timetable t = service.update(50L, form());
        assertThat(t.getPeriodNumber()).isEqualTo(2);
    }

    @Test
    void translatesConstraintViolation() {
        when(timetableRepository.saveAndFlush(any())).thenThrow(new DataIntegrityViolationException("uk"));
        assertThatThrownBy(() -> service.create(form())).isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void gridPlacesEntries() {
        Timetable t = new Timetable();
        t.setDayOfWeek(DayOfWeek.WEDNESDAY);
        t.setPeriodNumber(3);
        when(timetableRepository.findBySection(10L)).thenReturn(List.of(t));
        TimetableGrid grid = service.sectionGrid(10L);
        assertThat(grid.getRows()).hasSize(6);
        assertThat(grid.get(DayOfWeek.WEDNESDAY, 3)).isSameAs(t);
        assertThat(grid.getRows().get(2).getCells().get(2)).isSameAs(t);
        assertThat(grid.getEntryCount()).isEqualTo(1);
    }
}
