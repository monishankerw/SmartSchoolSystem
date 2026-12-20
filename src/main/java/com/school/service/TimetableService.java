package com.school.service;

import com.school.dto.TimetableForm;
import com.school.dto.TimetableGrid;
import com.school.entity.Section;
import com.school.entity.Subject;
import com.school.entity.Teacher;
import com.school.entity.Timetable;
import com.school.exception.BusinessException;
import com.school.exception.DuplicateResourceException;
import com.school.exception.ResourceNotFoundException;
import com.school.repository.SectionRepository;
import com.school.repository.SubjectRepository;
import com.school.repository.TeacherRepository;
import com.school.repository.TimetableRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Weekly class timetables with section and teacher clash detection. */
@Service
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final SectionRepository sectionRepository;
    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final AuditService auditService;

    public TimetableService(TimetableRepository timetableRepository, SectionRepository sectionRepository,
                            SubjectRepository subjectRepository, TeacherRepository teacherRepository,
                            AuditService auditService) {
        this.timetableRepository = timetableRepository;
        this.sectionRepository = sectionRepository;
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.auditService = auditService;
    }

    /** Weekly grid (MONDAY..SATURDAY x periods 1..8) of a section. */
    @Transactional(readOnly = true)
    public TimetableGrid sectionGrid(Long sectionId) {
        return new TimetableGrid(timetableRepository.findBySection(sectionId));
    }

    /** Weekly grid of a teacher across all sections. */
    @Transactional(readOnly = true)
    public TimetableGrid teacherGrid(Long teacherId) {
        return new TimetableGrid(timetableRepository.findByTeacher(teacherId));
    }

    @Transactional(readOnly = true)
    public Optional<Teacher> teacherOfUser(Long userId) {
        return userId == null ? Optional.empty() : teacherRepository.findByUserId(userId);
    }

    @Transactional(readOnly = true)
    public Teacher getTeacher(Long teacherId) {
        return teacherRepository.findWithEmployeeById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher", teacherId));
    }

    @Transactional(readOnly = true)
    public List<Teacher> activeTeachers() {
        return teacherRepository.findAllActive();
    }

    @Transactional(readOnly = true)
    public Timetable get(Long id) {
        return timetableRepository.findWithDetailsById(id).orElseThrow(() -> new ResourceNotFoundException("Timetable entry", id));
    }

    @Transactional(readOnly = true)
    public TimetableForm formFor(Long id) {
        Timetable t = get(id);
        TimetableForm f = new TimetableForm();
        f.setId(t.getId());
        f.setSectionId(t.getSection().getId());
        f.setDayOfWeek(t.getDayOfWeek());
        f.setPeriodNumber(t.getPeriodNumber());
        f.setStartTime(t.getStartTime());
        f.setEndTime(t.getEndTime());
        f.setSubjectId(t.getSubject().getId());
        f.setTeacherId(t.getTeacher() != null ? t.getTeacher().getId() : null);
        f.setRoomNo(t.getRoomNo());
        return f;
    }

    @Transactional
    public Timetable create(TimetableForm form) {
        return save(new Timetable(), form, null);
    }

    @Transactional
    public Timetable update(Long id, TimetableForm form) {
        return save(get(id), form, id);
    }

    @Transactional
    public void delete(Long id) {
        Timetable t = get(id);
        timetableRepository.delete(t);
        timetableRepository.flush();
        auditService.log("DELETE", "Timetable", id, describe(t));
    }

    private Timetable save(Timetable t, TimetableForm form, Long id) {
        if (form.getStartTime() == null || form.getEndTime() == null || !form.getEndTime().isAfter(form.getStartTime())) {
            throw new BusinessException("The end time must be after the start time.");
        }
        if (form.getPeriodNumber() == null || form.getPeriodNumber() < 1 || form.getPeriodNumber() > TimetableGrid.PERIODS) {
            throw new BusinessException("Period must be between 1 and " + TimetableGrid.PERIODS + ".");
        }
        if (!TimetableGrid.DAYS.contains(form.getDayOfWeek())) {
            throw new BusinessException("Classes are scheduled from Monday to Saturday.");
        }
        Section section = sectionRepository.findWithDetailsById(form.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section", form.getSectionId()));
        Subject subject = subjectRepository.findById(form.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject", form.getSubjectId()));
        if (!Objects.equals(subject.getSchoolClass().getId(), section.getSchoolClass().getId())) {
            throw new BusinessException("Subject " + subject.getName() + " is not taught in "
                    + section.getSchoolClass().getName() + ".");
        }
        Teacher teacher = form.getTeacherId() == null ? null : getTeacher(form.getTeacherId());

        boolean sectionClash = id == null
                ? timetableRepository.existsBySectionIdAndDayOfWeekAndPeriodNumber(section.getId(), form.getDayOfWeek(),
                        form.getPeriodNumber())
                : timetableRepository.existsBySectionIdAndDayOfWeekAndPeriodNumberAndIdNot(section.getId(),
                        form.getDayOfWeek(), form.getPeriodNumber(), id);
        if (sectionClash) {
            throw new DuplicateResourceException(section.getDisplayName() + " already has a class in period "
                    + form.getPeriodNumber() + " on " + dayName(form) + ".");
        }
        if (teacher != null) {
            boolean teacherClash = id == null
                    ? timetableRepository.existsByTeacherIdAndDayOfWeekAndPeriodNumber(teacher.getId(),
                            form.getDayOfWeek(), form.getPeriodNumber())
                    : timetableRepository.existsByTeacherIdAndDayOfWeekAndPeriodNumberAndIdNot(teacher.getId(),
                            form.getDayOfWeek(), form.getPeriodNumber(), id);
            if (teacherClash) {
                throw new DuplicateResourceException(teacher.getFullName() + " is already teaching another class in period "
                        + form.getPeriodNumber() + " on " + dayName(form) + ".");
            }
        }

        t.setSection(section);
        t.setDayOfWeek(form.getDayOfWeek());
        t.setPeriodNumber(form.getPeriodNumber());
        t.setStartTime(form.getStartTime());
        t.setEndTime(form.getEndTime());
        t.setSubject(subject);
        t.setTeacher(teacher);
        t.setRoomNo(StringUtils.hasText(form.getRoomNo()) ? form.getRoomNo().trim() : null);
        Timetable saved;
        try {
            saved = timetableRepository.saveAndFlush(t);
        } catch (DataIntegrityViolationException e) {
            throw new DuplicateResourceException("This slot was just taken by another entry for the section or teacher.");
        }
        auditService.log(id == null ? "CREATE" : "UPDATE", "Timetable", saved.getId(), describe(saved));
        return saved;
    }

    private static String dayName(TimetableForm form) {
        String d = form.getDayOfWeek().name();
        return d.charAt(0) + d.substring(1).toLowerCase();
    }

    private static String describe(Timetable t) {
        return t.getSection().getDisplayName() + " " + t.getDayOfWeek() + " P" + t.getPeriodNumber() + ": "
                + t.getSubject().getName() + (t.getTeacher() != null ? " (" + t.getTeacher().getFullName() + ")" : "");
    }
}
