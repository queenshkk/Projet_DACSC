package hepl.faad.api.controller;

import com.sun.net.httpserver.HttpExchange;
import hepl.faad.api.service.SubjectService;
import hepl.faad.api.util.HttpUtils;
import hepl.faad.api.util.Trace;
import hepl.faad.model.entity.Subject;

import java.io.IOException;
import java.util.List;

public class SubjectController {
    private final SubjectService subjectService;

    public SubjectController(SubjectService subjectService)
    {
        this.subjectService = subjectService;
    }

    public void getAll(HttpExchange exchange) throws IOException
    {
        Trace.log("CONTROLLER", "SubjectController.getAll() -> appel du Service");
        List<Subject> subjects = subjectService.findAll();

        Trace.log("CONTROLLER", "Retour du Service : " + subjects.size() + " sujet(s) -> JSON / HTTP 200");

        HttpUtils.sendJson(exchange, 200, subjects);
    }
}
